package zip.nebula.client.feature.combat;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.bal.BalBossFightTask;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.mining.HeatManagementTask;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.BalModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BalMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final BalMacroFeature INSTANCE = new BalMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] {
        new PropertyReference1Impl(BalMacroFeature.class, "shortbowSlot", "getShortbowSlot()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "witherCloak", "getWitherCloak()Z", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "autoRefillArrows", "getAutoRefillArrows()Z", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "arrowType", "getArrowType()I", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "arrowMaterialsFromSacks", "getArrowMaterialsFromSacks()Z", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "loadout", "getLoadout()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "heatManagement", "getHeatManagement()Z", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "heatTrigger", "getHeatTrigger()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "heatBottleCount", "getHeatBottleCount()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(BalMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory balMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Bal Macro", null, 2, null
    );
    public static final SettingCategory heatManagementCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), "Heat Management", null, 2, null
    );

    public static final Role role = Role.Alpha;
    public static final AreaRequirement component = new AreaRequirement("Khazad-d\u00fbm", (Function0) BalMacroFeature::shouldBalMacro);
    public static final String LABEL = "Go to Khazad-d\u00fbm and start it there.";
    public static final boolean ACTIVE = false;

    public static final KeybindSetting toggleBalMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Bal Macro",
        null,
        (Function1) boolVal -> BalMacroFeature.handleBalMacroAlt(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );

    public static final SliderSetting shortbowSlotSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Shortbow Slot", "The hotbar slot of your shortbow (Terminator, Juju...).", 1.0, 8.0, 0, null, null, null, 448, null
    );

    public static final ToggleSetting witherCloakSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Use Wither Cloak",
        "Turns on the Wither Cloak Sword's Creeper Veil when shooting at Bal starts and off again when it stops. Needs the sword in your hotbar.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting autoRefillArrowsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Auto Refill Arrows", "Automatically refill arrows via Jax when arrow count drops below 64.", null, null, 24, null
    );

    public static final DropdownSetting arrowTypeSetting = FeatureBase.selectorSettingWithDefaults(
        INSTANCE,
        0,
        "Arrow Type",
        "Arrow type to refill via Jax.",
        ArrowQuiverRefillTask.INSTANCE.getLabelArray(),
        (Function0) BalMacroFeature::shouldBalMacroFast,
        null,
        32,
        null
    );

    public static final ToggleSetting arrowMaterialsFromSacksSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Use Items From Sacks",
        "Skip buying materials on the Bazaar and fill the quiver at Jax straight from your sacks.",
        (Function0) BalMacroFeature::isBalMacro,
        null,
        16,
        null
    );

    public static final SliderSetting loadoutSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0, "Loadout", "Loadout slot swapped in when the macro starts. 0 disables swapping.", 0, 27, 0, null, null, null, 480, null
    );

    public static final ToggleSetting heatManagementSetting = SettingCategory.invokeWithDefaults(
        heatManagementCategory,
        false,
        "Enable Heat Management",
        "Drinks Water Bottles bought from the Alchemist when Heat gets high, between fights. Requires an Abiphone with the Alchemist contact",
        null,
        null,
        24,
        null
    );

    public static final SliderSetting heatTriggerSetting = SettingCategory.invokeWithDefaults(
        heatManagementCategory, 80.0, "Heat Trigger", null, 50.0, 100.0, 0, null, (Function0) BalMacroFeature::shouldBalMacroSafe, null, 324, null
    );

    public static final SliderSetting heatBottleCountSetting = SettingCategory.invokeWithDefaults(
        heatManagementCategory, 3.0, "Bottle Count", null, 1.0, 5.0, 0, null, (Function0) BalMacroFeature::shouldBalMacroNow, null, 324, null
    );

    public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null
    );

    public static final List<?> ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Bal Stats",
            null,
            (Function0) BalMacroFeature::shouldBalMacroDirect,
            null,
            BalHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );

    public static final MacroStatsTracker.NamedEntry killsStat = INSTANCE.getSessionStats().getText("Kills");
    public static long lastTimestamp;
    public static long activeLastTimestamp;

    public BalMacroFeature() {
        super("Bal Macro", BalModule.INSTANCE, null, 0L, 12, null);
    }

    private Number getShortbowSlot() {
        return (Number) shortbowSlotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getWitherCloak() {
        return (Boolean) witherCloakSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getAutoRefillArrows() {
        return (Boolean) autoRefillArrowsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private int getArrowType() {
        return ((Number) arrowTypeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    private boolean getArrowMaterialsFromSacks() {
        return (Boolean) arrowMaterialsFromSacksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Number getLoadout() {
        return (Number) loadoutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private boolean getHeatManagement() {
        return (Boolean) heatManagementSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private Number getHeatTrigger() {
        return (Number) heatTriggerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    private Number getHeatBottleCount() {
        return (Number) heatBottleCountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public final long getLastTimestamp() {
        return lastTimestamp;
    }

    public final long getActiveLastTimestamp() {
        return activeLastTimestamp;
    }

    public final MacroStatsTracker.NamedEntry getKillsStat() {
        return killsStat;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return balMacroCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public List<?> getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleBalMacroSetting;
    }

    @Override
    public String getNoReturnReason() {
        return LABEL;
    }

    @Override
    public boolean shouldReturnBack() {
        return ACTIVE;
    }

    @Override
    public boolean onEnable() {
        int shortbowSlot = this.getShortbowSlot().intValue();
        if (!ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getInventory().getItem(shortbowSlot - 1))) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Put a shortbow in slot " + shortbowSlot + ".");
            return false;
        }
        if (!BalBossFightTask.INSTANCE.shouldBossFight()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Stand on top of the Topaz crystal's barrier box, then start.");
            return false;
        }
        if (this.getHeatManagement() && SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) <= 0) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Heat Management needs an Abiphone in your inventory!");
            return false;
        }
        if (this.getWitherCloak() && VoidgloomSummonController.INSTANCE.getWitherCloak() == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Use Wither Cloak is on, but there's no Wither Cloak Sword in your hotbar!");
            return false;
        }
        int loadout = this.getLoadout().intValue();
        if (loadout > 0) {
            LoadoutSwapperTask.INSTANCE.applyCountPrimary(
                loadout,
                new LoadoutSwapperTask.LoadoutSettings(
                    BalMacroFeature::updateBalMacroSafe,
                    () -> handleBalMacro(loadout)
                )
            );
        }
        return true;
    }

    @Override
    public void onDisable() {
        LoadoutSwapperTask.INSTANCE.stopTask();
        BalBossFightTask.INSTANCE.stopTask();
    }

    @Override
    public void onFullPause() {
        this.onDisable();
    }

    @Override
    public void onSchedulerBreakStart() {
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (BalBossFightTask.INSTANCE.isRunning() || LoadoutSwapperTask.INSTANCE.isRunning()) {
            return;
        }
        int shortbowIdx = this.getShortbowSlot().intValue() - 1;
        ArrowQuiverRefillTask.Settings arrowSettings = this.getAutoRefillArrows()
            ? new ArrowQuiverRefillTask.Settings(
                ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(this.getArrowType()),
                this.getArrowMaterialsFromSacks()
            )
            : null;
        HeatManagementTask.Settings heatSettings = this.getHeatManagement()
            ? new HeatManagementTask.Settings(this.getHeatTrigger().intValue(), this.getHeatBottleCount().intValue())
            : null;
        Function1 stopRef = err -> {
            handleBalMacroFeature(this, (String) err);
            return Unit.INSTANCE;
        };
        BalBossFightTask.Settings fightSettings = new BalBossFightTask.Settings(
            shortbowIdx,
            this.getMacroName(),
            heatSettings,
            this.getWitherCloak(),
            arrowSettings,
            BalMacroFeature::updateBalMacro,
            stopRef
        );
        BalBossFightTask.INSTANCE.handleResult(Unit.INSTANCE, fightSettings);
    }

    private void handleText(String reason) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), reason);
        NebulaRuntime.processCompletionCallbackSecondary(BalMacroFeature::updateBalMacroNow);
    }

    private static Unit handleBalMacro(int loadout) {
        INSTANCE.handleText("Couldn't swap to loadout " + loadout + ".");
        return Unit.INSTANCE;
    }

    private static Unit updateBalMacroSafe() {
        return Unit.INSTANCE;
    }

    public static final void updateBalMacro() {
        killsStat.applyDistance(1.0);
        lastTimestamp += BalBossFightTask.INSTANCE.getActiveLastTimestamp();
        activeLastTimestamp = System.currentTimeMillis();
    }

    public static final void updateBalMacroNow() {
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
    }

    public static final void handleBalMacroFeature(BalMacroFeature feature, String reason) {
        feature.handleText(reason);
    }

    public static final Unit handleBalMacroAlt(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean shouldBalMacro() {
        return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Khazad-d\u00fbm");
    }

    public static final boolean shouldBalMacroNow() {
        return !INSTANCE.getHeatManagement();
    }

    public static final boolean shouldBalMacroSafe() {
        return !INSTANCE.getHeatManagement();
    }

    public static final boolean shouldBalMacroDirect() {
        return INSTANCE.getShowHud();
    }

    public static final boolean shouldBalMacroFast() {
        return !INSTANCE.getAutoRefillArrows();
    }

    public static final boolean isBalMacro() {
        return !INSTANCE.getAutoRefillArrows()
            || ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(INSTANCE.getArrowType()).getIngredient() == null;
    }

    public static final class BalHudSingletons {
        public static final BalHudSingletons INSTANCE = new BalHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            1171249653,
            false,
            (Function2) (composer, number) -> renderBalHud((Composer) composer, ((Number) number).intValue())
        );

        public static final Unit renderBalHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                BalMacroHudOverlay.renderBalMacro(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getComposableContent() {
            return composableContent;
        }
    }

    public static final class BalMacroHudOverlay {
        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final void renderBalMacro(Composer composer, int idx) {
            Composer groupComposer = composer.startRestartGroup(2020889501);
            if (groupComposer.shouldExecute(idx != 0, idx & 1)) {
                HudLayoutRegistry.INSTANCE.getTimestampSecondary();
                CompositionLocal localEditMode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
                boolean editMode = (Boolean) groupComposer.consume(localEditMode);
                long kills = (long) BalMacroFeature.INSTANCE.getKillsStat().getDistance();
                String avgFightText = formatAverageFight(editMode, kills);
                String sinceKillText = formatSinceLastKill(editMode);
                String phaseLabel = editMode
                    ? BalBossFightTask.FightPhase.SHOOTING.getLabel()
                    : BalBossFightTask.INSTANCE.getFightPhase().getLabel();
                MacroHudComponents.renderSection(
                    "Bal Macro",
                    "diamond_sword.png",
                    null,
                    phaseLabel,
                    0L,
                    null,
                    null,
                    0.0F,
                    false,
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                        -481374148,
                        true,
                        (Function3) (columnScope, innerComposer, innerIdx) -> renderBalMacro(
                            editMode,
                            avgFightText,
                            sinceKillText,
                            (ColumnScope) columnScope,
                            (Composer) innerComposer,
                            ((Number) innerIdx).intValue()
                        ),
                        groupComposer,
                        54
                    ),
                    groupComposer,
                    54,
                    6,
                    1012
                );
            } else {
                groupComposer.skipToGroupEnd();
            }
            ScopeUpdateScope scopeUpdate = groupComposer.endRestartGroup();
            if (scopeUpdate != null) {
                scopeUpdate.updateScope(
                    (Function2) (nextComposer, changed) -> renderBalMacro(
                        idx, (Composer) nextComposer, ((Number) changed).intValue()
                    )
                );
            }
        }

        private static String formatAverageFight(boolean editMode, long kills) {
            if (editMode) {
                return "38s";
            }
            if (kills <= 0L) {
                return "-";
            }
            long avgMs = BalMacroFeature.INSTANCE.getLastTimestamp() / kills;
            return NebulaRuntime.resolveTextExtra(DurationKt.toDuration(avgMs, DurationUnit.MILLISECONDS));
        }

        private static String formatSinceLastKill(boolean editMode) {
            if (editMode) {
                return "52s";
            }
            long lastKillMs = BalMacroFeature.INSTANCE.getActiveLastTimestamp();
            if (lastKillMs <= 0L) {
                return "-";
            }
            long elapsedMs = System.currentTimeMillis() - lastKillMs;
            return NebulaRuntime.resolveTextExtra(DurationKt.toDuration(elapsedMs, DurationUnit.MILLISECONDS));
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderBalMacro(
            boolean editMode,
            String avgFightText,
            String sinceKillText,
            ColumnScope columnScope,
            Composer composer,
            int idx
        ) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                HudStat killsStatEntry = editMode
                    ? new HudStat("Kills", "24 (41/h)")
                    : MacroHudComponents.resolveText("Kills", BalMacroFeature.INSTANCE.getKillsStat());
                List<HudStat> stats = CollectionsKt.listOf(
                    killsStatEntry,
                    new HudStat("Avg Fight", avgFightText),
                    new HudStat("Since Last Kill", sinceKillText)
                );
                MacroHudComponents.renderSectionExtra(
                    stats,
                    CollectionsKt.listOf(MacroHudComponents.createSessionTime(BalMacroFeature.INSTANCE.getSessionStats())),
                    composer,
                    HudStat.COMPOSE_STABILITY | (HudStat.COMPOSE_STABILITY << 3)
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final Unit renderBalMacro(int idx, Composer composer, int changed) {
            renderBalMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
        }
    }
}
