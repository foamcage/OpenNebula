package zip.nebula.client.feature.miningqol;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.miningqol.metaldetector.DivanScavengedTools;
import zip.nebula.client.feature.miningqol.metaldetector.MetalDetectorMacroTask;
import zip.nebula.client.feature.miningqol.metaldetector.MetalDetectorSolver;
import zip.nebula.client.feature.miningqol.metaldetector.ScavengedToolSpec;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MetalDetectorMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final MetalDetectorMacroFeature INSTANCE = new MetalDetectorMacroFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[] {
        new PropertyReference1Impl(MetalDetectorMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(MetalDetectorMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MetalDetectorMacroFeature.class, "stashTools", "getStashTools()Z", 0),
        new PropertyReference1Impl(MetalDetectorMacroFeature.class, "solverOverlay", "getSolverOverlay()Z", 0),
        new PropertyReference1Impl(MetalDetectorMacroFeature.class, "showTracer", "getShowTracer()Z", 0),
        new PropertyReference1Impl(MetalDetectorMacroFeature.class, "announceTreasure", "getAnnounceTreasure()Z", 0),
        new PropertyReference1Impl(MetalDetectorMacroFeature.class, "showTimeTaken", "getShowTimeTaken()Z", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );

    public static final KeybindSetting toggleMetalDetectorMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Metal Detector Macro",
        null,
        boolVal -> handleDetectorMacro((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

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

    public static final List<?> ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Metal Detector Stats",
            null,
            MetalDetectorMacroFeature::shouldDetectorMacroDirect,
            null,
            MetalDetectorHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );

    public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        0.8,
        "Rotation Multiplier",
        "Lower is faster",
        0.3,
        2.0,
        1,
        null,
        null,
        null,
        448,
        null
    );

    public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);

    public static final ToggleSetting stashToolsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Stash Scavenged Tools",
        "Once you carry every tool that has backpacks picked, put them all away, so they keep dropping evenly",
        null,
        null,
        24,
        null
    );

    public static final List<OrderableMultiSelectSetting> ACTIVE_ITEMS;
    public static final ToggleSetting solverOverlayDelegate;
    public static final ToggleSetting showTracerDelegate;
    public static final ToggleSetting announceTreasureDelegate;
    public static final ToggleSetting showTimeTakenDelegate;
    public static final MacroStatsTracker.NamedEntry chests;
    public static String label;
    public static double threshold;
    public static int counter;

    static {
        ACTIVE_ITEMS = createToolBackpackSettings();
        solverOverlayDelegate = createPremiumToggleSetting(
            INSTANCE,
            false,
            "Solver Overlay",
            "Show the treasure without running the macro",
            MetalDetectorMacroFeature::shouldDetectorMacro
        );
        showTracerDelegate = createPremiumToggleSetting(
            INSTANCE,
            true,
            "Treasure Tracer",
            null,
            MetalDetectorMacroFeature::shouldDetectorMacro
        );
        announceTreasureDelegate = createPremiumToggleSetting(
            INSTANCE,
            true,
            "Announce Treasure In Chat",
            null,
            MetalDetectorMacroFeature::shouldDetectorMacroFast
        );
        showTimeTakenDelegate = createPremiumToggleSetting(
            INSTANCE,
            false,
            "Show Time Taken",
            null,
            MetalDetectorMacroFeature::shouldDetectorMacroNow
        );
        chests = INSTANCE.getSessionStats().getText("Chests");
        label = "-";
    }

    public MetalDetectorMacroFeature() {
        super("Metal Detector Macro", MiningQolModule.INSTANCE, null, 0L, 12, null);
    }

    private static List<OrderableMultiSelectSetting> createToolBackpackSettings() {
        String[] backpackLabels = new String[18];
        for (int idx = 0; idx < 18; idx++) {
            backpackLabels[idx] = "Backpack " + (idx + 1);
        }
        List<OrderableMultiSelectSetting> settingsList = new ArrayList<>();
        for (Object rawSpec : DivanScavengedTools.getITEMS()) {
            ScavengedToolSpec spec = (ScavengedToolSpec) rawSpec;
            settingsList.add(FeatureBase.multiSelectorSettingWithDefaults(
                INSTANCE,
                new int[0],
                spec.getLabel(),
                "Backpacks to put it in, tried in order. Full or locked ones are skipped.",
                backpackLabels,
                null,
                MetalDetectorMacroFeature::shouldDetectorMacroSafe,
                null,
                80,
                null
            ));
        }
        return settingsList;
    }

    private static ToggleSetting createPremiumToggleSetting(
        MetalDetectorMacroFeature feature,
        boolean defaultValue,
        String name,
        String description,
        Function0<Boolean> hiddenCondition
    ) {
        return SettingCategory.invokeWithDefaults(
            feature.getSettingCategory(),
            defaultValue,
            name,
            description,
            () -> !NebulaClient.INSTANCE.hasRole(Role.Premium) || Boolean.TRUE.equals(hiddenCondition.invoke()),
            null,
            16,
            null
        );
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleMetalDetectorMacroSetting;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return travelController;
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final Number getRotationSpeed() {
        return (Number) rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getStashTools() {
        return (Boolean) stashToolsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final boolean getSolverOverlay() {
        return (Boolean) solverOverlayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final boolean getShowTracer() {
        return (Boolean) showTracerDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final boolean getAnnounceTreasure() {
        return (Boolean) announceTreasureDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final boolean getShowTimeTaken() {
        return (Boolean) showTimeTakenDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final MacroStatsTracker.NamedEntry getChests() {
        return chests;
    }

    public final String getLabel() {
        return label;
    }

    public final double getThreshold() {
        return threshold;
    }

    public final String getText() {
        if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this)) {
            return MetalDetectorMacroTask.INSTANCE.getText();
        }
        return "Idle";
    }

    public static final boolean shouldDetectorMacro() {
        return false;
    }

    public static final boolean shouldDetectorMacroNow() {
        return !INSTANCE.getSolverOverlay();
    }

    public static final boolean shouldDetectorMacroFast() {
        return !INSTANCE.getSolverOverlay();
    }

    public static final boolean shouldDetectorMacroSafe() {
        return !INSTANCE.getStashTools();
    }

    public static final boolean shouldDetectorMacroDirect() {
        return INSTANCE.getShowHud();
    }

    public static final Unit handleDetectorMacro(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleText(String lootItem, double secondsElapsed) {
        label = lootItem;
        double cumulative = threshold * (double) counter + secondsElapsed;
        counter++;
        threshold = cumulative / (double) counter;
        chests.applyDistance(1.0);
        return Unit.INSTANCE;
    }

    public static final Unit handleText(String failureMessage) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), failureMessage + ", disabling.");
        DesktopNotificationService.INSTANCE.processText(INSTANCE.getMacroName(), failureMessage);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    @Override
    public boolean onEnable() {
        if (!MetalDetectorSolver.INSTANCE.isMetalDetector()) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "You must be in the Mines of Divan!");
            return false;
        }
        boolean hasDetectorInHotbar = SkyBlockMenuHelper.INSTANCE.resolveCount("DWARVEN_METAL_DETECTOR") != null;
        boolean hasDetectorInInventory = SkyBlockMenuHelper.invokeWithDefaults(
            SkyBlockMenuHelper.INSTANCE,
            "DWARVEN_METAL_DETECTOR",
            false,
            2,
            null
        ) > 0;
        if (!hasDetectorInHotbar && !hasDetectorInInventory) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "You need a Metal Detector (get one from any Keeper)!");
            return false;
        }
        return true;
    }

    @Override
    public void onDisable() {
        MetalDetectorMacroTask.INSTANCE.stopIfRunning();
    }

    @Override
    public void onFullPause() {
        onDisable();
    }

    @Override
    public void onSchedulerBreakStart() {
        MetalDetectorMacroTask.INSTANCE.stopIfRunning();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (MetalDetectorMacroTask.INSTANCE.isRunning()) {
            return;
        }
        List<Pair<ScavengedToolSpec, List<Integer>>> stashPlan = getStashTools()
            ? buildStashPlan()
            : CollectionsKt.emptyList();
        Function2<Object, Object, Unit> onClaim = (lootObj, secObj) ->
            handleText((String) lootObj, KotlinReflectBridge.unboxDouble(secObj));
        Function1<Object, Unit> onFail = errObj -> handleText((String) errObj);
        MetalDetectorMacroTask.INSTANCE.handleResult(
            Unit.INSTANCE,
            new MetalDetectorMacroTask.Settings(
                getTravelConfig(),
                getRotationSpeed().doubleValue(),
                stashPlan,
                onClaim,
                onFail
            )
        );
    }

    private static List<Pair<ScavengedToolSpec, List<Integer>>> buildStashPlan() {
        Iterator<?> specIt = DivanScavengedTools.getITEMS().iterator();
        Iterator<OrderableMultiSelectSetting> settingIt = ACTIVE_ITEMS.iterator();
        List<Pair<ScavengedToolSpec, List<Integer>>> configured = new ArrayList<>();
        while (specIt.hasNext() && settingIt.hasNext()) {
            ScavengedToolSpec spec = (ScavengedToolSpec) specIt.next();
            int[] rawSelected = (int[]) settingIt.next().getValue();
            if (rawSelected.length == 0) {
                continue;
            }
            List<Integer> oneBasedBackpacks = new ArrayList<>(rawSelected.length);
            for (int zeroBased : rawSelected) {
                oneBasedBackpacks.add(zeroBased + 1);
            }
            configured.add(TuplesKt.to(spec, CollectionsKt.sorted(oneBasedBackpacks)));
        }
        return configured;
    }

    public static final class MetalDetectorHudSingletons {

        public static final MetalDetectorHudSingletons INSTANCE = new MetalDetectorHudSingletons();

        @SuppressWarnings({ "unchecked", "rawtypes" })
        public static Function2<Composer, Integer, Unit> composableContent = (Function2) ComposableLambdaKt.composableLambdaInstance(
            121743357,
            false,
            (Function2<Composer, Integer, Unit>) (composer, changed) -> renderDetectorHud(composer, changed)
        );

        @SuppressWarnings("rawtypes")
        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderDetectorHud(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                MetalDetectorHudOverlay.renderMetalDetectorNow(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class MetalDetectorHudOverlay {

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        private static void renderMetalDetector(Composer composer, int changed) {
            composer = composer.startRestartGroup(1680910422);
            if (composer.shouldExecute(changed != 0, changed & 1)) {
                MacroStatsTracker.NamedEntry chestsStat = MetalDetectorMacroFeature.INSTANCE.getChests();
                MacroHudComponents.renderSection(
                    "Metal Detector",
                    "amethyst_shard.png",
                    null,
                    MetalDetectorMacroFeature.INSTANCE.getText(),
                    0L,
                    null,
                    "BETA",
                    0.0F,
                    false,
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                        1773764981,
                        true,
                        (Function3<ColumnScope, Composer, Integer, Unit>) (columnScope, innerComposer, innerChanged) ->
                            renderMetalDetector(chestsStat, columnScope, innerComposer, innerChanged),
                        composer,
                        54
                    ),
                    composer,
                    1572918,
                    6,
                    948
                );
            } else {
                composer.skipToGroupEnd();
            }
            ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
            if (scopeUpdateScope != null) {
                scopeUpdateScope.updateScope(
                    (Function2<Composer, Integer, Unit>) (recomposeComposer, recomposeChanged) ->
                        renderMetalDetector(changed, recomposeComposer, recomposeChanged)
                );
            }
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderMetalDetector(
            MacroStatsTracker.NamedEntry chestsStat,
            ColumnScope columnScope,
            Composer composer,
            int changed
        ) {
            if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
                MacroHudComponents.renderSection(
                    "Chests / HR",
                    String.format("%,.0f", chestsStat.getDistancePrimary()),
                    0L,
                    composer,
                    6,
                    4
                );
                List<HudStat> leftStats = CollectionsKt.listOf(
                    new HudStat("Chests", String.format("%,d", (long) chestsStat.getDistance())),
                    new HudStat("Avg Time", String.format("%.1fs", MetalDetectorMacroFeature.INSTANCE.getThreshold()))
                );
                List<HudStat> rightStats = CollectionsKt.listOf(
                    MacroHudComponents.createSessionTime(MetalDetectorMacroFeature.INSTANCE.getSessionStats()),
                    MacroHudComponents.resolveTarget()
                );
                MacroHudComponents.renderSectionExtra(
                    leftStats,
                    rightStats,
                    composer,
                    HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
                );
                MacroHudComponents.renderSectionPrimary(
                    "Last Loot",
                    MetalDetectorMacroFeature.INSTANCE.getLabel(),
                    0L,
                    composer,
                    6,
                    4
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderMetalDetector(int changed, Composer composer, int ignored) {
            renderMetalDetector(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
            return Unit.INSTANCE;
        }

        public static final void renderMetalDetectorNow(Composer composer, int changed) {
            renderMetalDetector(composer, changed);
        }
    }
}
