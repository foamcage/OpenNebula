package zip.nebula.client.feature.farming;

import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.farming.pest.PestVacuumController;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.farming.PestsModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;

public final class PestMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final PestMacroFeature INSTANCE = new PestMacroFeature();
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting togglePestMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Pest Macro",
        null,
        (Function1) boolVal -> PestMacroFeature.resolveEnabled(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final MacroTravelSettings macroTravel;
    public static final WarpRoute clientClass = new WarpRoute(
        "Pest Macro Travel",
        "garden",
        SkyBlockProfileTracker.Stage.GARDEN,
        CollectionsKt.emptyList()
    );
    public static final AreaRequirement primaryClientClass = AreaRequirement.COMPANION.ofIsland(
        SkyBlockProfileTracker.Stage.GARDEN
    );

    static {
        FeatureBase featureBase = INSTANCE;
        MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{
            MacroTravelSettings.Mode.WALK,
            MacroTravelSettings.Mode.FLY
        };
        macroTravel = new MacroTravelSettings(featureBase, SetsKt.setOf(modes), SetsKt.emptySet());
    }

    public PestMacroFeature() {
        super("Pest Macro", PestsModule.INSTANCE, null, 0L, 12, null);
    }

    @Override
    public void onFullPause() {
        this.onDisable();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return primaryClientClass;
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Override
    public void onDisable() {
        PestVacuumController.INSTANCE.stopIfRunning();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return togglePestMacroSetting;
    }

    @Override
    public boolean onEnable() {
        return true;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getClientClass();
    }

    @Override
    public void onSchedulerBreakStart() {
        PestVacuumController.INSTANCE.stopIfRunning();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    public WarpRoute getClientClass() {
        return clientClass;
    }

    public static final void processTarget() {
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!PestVacuumController.INSTANCE.isRunning()) {
            PestVacuumController.INSTANCE.processUnit(
                Unit.INSTANCE,
                new PestVacuumController.Settings((Runnable) PestMacroFeature::processTarget)
            );
        }
    }
}
