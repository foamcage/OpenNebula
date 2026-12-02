package zip.nebula.client.feature.farming;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.farming.visitor.VisitorsHudView;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.farming.VisitorsModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.rotation.core.RotationController;

public final class VisitorsMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final VisitorsMacroFeature INSTANCE = new VisitorsMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(VisitorsMacroFeature.class, "sellItemsFirst", "getSellItemsFirst()Z", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "sellInventory", "getSellInventory()Z", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "sellSacks", "getSellSacks()Z", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "maxPaymentPerVisitor", "getMaxPaymentPerVisitor()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "uncommonVisitorsOption", "getUncommonVisitorsOption()I", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "rareVisitorsOption", "getRareVisitorsOption()I", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "legendaryVisitorsOption", "getLegendaryVisitorsOption()I", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "mythicVisitorsOption", "getMythicVisitorsOption()I", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "specialVisitorsOption", "getSpecialVisitorsOption()I", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "ignoredVisitors", "getIgnoredVisitors()Ljava/util/List;", 0),
        new PropertyReference1Impl(VisitorsMacroFeature.class, "refusedVisitors", "getRefusedVisitors()Ljava/util/List;", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggleVisitorsMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Visitors Macro",
        null,
        (Function1) boolVal -> VisitorsMacroFeature.onEnabled(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final WarpRoute visitorsMacroTravel = new WarpRoute(
        "Visitors Macro Travel",
        "garden",
        SkyBlockProfileTracker.Stage.GARDEN,
        CollectionsKt.emptyList()
    );
    public static final AreaRequirement context = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GARDEN);
    public static final MacroTravelSettings macroTravel;
    public static final ToggleSetting sellItemsFirstSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Sell Items First",
        "Sell items in bazaar before serving visitors",
        null,
        null,
        24,
        null
    );
    public static final ToggleSetting sellInventorySetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Sell Inventory",
        "Sell the inventory on the Bazaar before serving visitors. Requires the Cookie Buff.",
        null,
        null,
        24,
        null
    );
    public static final ToggleSetting sellSacksSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Sell Sacks",
        "Sell the sacks on the Bazaar before serving visitors. Requires the Cookie Buff.",
        null,
        null,
        24,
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
    public static final List visitorsMacroStats = CollectionsKt.listOf(
        new HudPanelEntry(
            "Visitors Macro Stats",
            (Function0) VisitorsMacroFeature::isReady,
            (Function0) VisitorsMacroFeature::isReadyPrimary,
            VisitorsMacroFeature.VisitorsHudComposables.INSTANCE.getFunction()
        )
    );
    public static final SliderSetting minimumVisitorsRequiredSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        5.0,
        "Minimum Visitors Required",
        "The minimum amount of visitors to wait for before starting to serve them",
        1.0,
        6.0,
        0,
        null,
        null,
        null,
        448,
        null
    );
    public static final SliderSetting maxPaymentPerVisitorSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        500.0,
        "Maximum Payment Per Visitor",
        "The maximum amount of coins to pay per item of a visitor in thousands",
        100.0,
        3000.0,
        0,
        null,
        null,
        null,
        448,
        null
    );
    public static final DropdownSetting uncommonVisitorsOptionDelegate;
    public static final DropdownSetting rareVisitorsOptionDelegate;
    public static final DropdownSetting legendaryVisitorsOptionDelegate;
    public static final DropdownSetting mythicVisitorsOptionDelegate;
    public static final DropdownSetting specialVisitorsOptionDelegate;
    public static final StringListSetting ignoredVisitorsDelegate;
    public static final StringListSetting refusedVisitorsSetting = FeatureBase.listSettingWithDefaults(
        INSTANCE,
        CollectionsKt.emptyList(),
        "Refused Visitors",
        null,
        0,
        0,
        null,
        null,
        124,
        null
    );

    static {
        MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{
            MacroTravelSettings.Mode.WALK,
            MacroTravelSettings.Mode.FLY
        };
        macroTravel = new MacroTravelSettings(INSTANCE, SetsKt.setOf(modes), SetsKt.emptySet());
        uncommonVisitorsOptionDelegate = createRarityOptionSetting(1, "Uncommon Visitors");
        rareVisitorsOptionDelegate = createRarityOptionSetting(1, "Rare Visitors");
        legendaryVisitorsOptionDelegate = createRarityOptionSetting(0, "Legendary Visitors");
        mythicVisitorsOptionDelegate = createRarityOptionSetting(0, "Mythic Visitors");
        specialVisitorsOptionDelegate = createRarityOptionSetting(0, "Special Visitors");
        String[] defaultIgnored = new String[]{"Taylor", "Spaceman"};
        ignoredVisitorsDelegate = FeatureBase.listSettingWithDefaults(
            INSTANCE,
            CollectionsKt.listOf(defaultIgnored),
            "Ignored Visitors",
            null,
            0,
            0,
            null,
            null,
            124,
            null
        );
    }

    public VisitorsMacroFeature() {
        super("Visitors Macro", VisitorsModule.INSTANCE, null, 0L, 12, null);
    }

    private static DropdownSetting createRarityOptionSetting(int defaultIndex, String label) {
        String[] options = new String[]{
            "Always Accept",
            "Accept if less than payment",
            "Accept if profitable",
            "Ignore",
            "Refuse"
        };
        return FeatureBase.selectorSettingWithDefaults(INSTANCE, defaultIndex, label, null, options, null, null, 52, null);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (VisitorServiceTask.INSTANCE.isRunning()) {
            return;
        }
        VisitorServiceTask.VisitorSettings settings = new VisitorServiceTask.VisitorSettings(
            this.getSellItemsFirst(),
            (Function0) VisitorsMacroFeature::runCallbackPrimary,
            (Function0) VisitorsMacroFeature::runCallback
        );
        VisitorServiceTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, settings);
    }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onDisable() {
        HotbarSlotStack.INSTANCE.resetState();
        this.resetTransientState();
    }

    @Override
    public void onFullPause() {
        this.resetTransientState();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        RotationController.INSTANCE.stopTask();
        VisitorServiceTask.INSTANCE.stopTask();
    }

    @Override
    public boolean shouldReturnBack() {
        return !VisitorServiceTask.INSTANCE.isRunning();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return context;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleVisitorsMacroSetting;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getVisitorsMacroTravel();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return visitorsMacroStats;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    public WarpRoute getVisitorsMacroTravel() {
        return visitorsMacroTravel;
    }

    public final SliderSetting getMinimumVisitorsRequired() {
        return minimumVisitorsRequiredSetting;
    }

    private boolean getSellItemsFirst() {
        return (Boolean) sellItemsFirstSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final boolean getSellInventory() {
        return (Boolean) sellInventorySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final boolean getSellSacks() {
        return (Boolean) sellSacksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final Number getMaxPaymentPerVisitor() {
        return (Number) maxPaymentPerVisitorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final int getUncommonVisitorsOption() {
        return ((Number) uncommonVisitorsOptionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
    }

    public final int getRareVisitorsOption() {
        return ((Number) rareVisitorsOptionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
    }

    public final int getLegendaryVisitorsOption() {
        return ((Number) legendaryVisitorsOptionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7])).intValue();
    }

    public final int getMythicVisitorsOption() {
        return ((Number) mythicVisitorsOptionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8])).intValue();
    }

    public final int getSpecialVisitorsOption() {
        return ((Number) specialVisitorsOptionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9])).intValue();
    }

    public final List getIgnoredVisitors() {
        return (List) ignoredVisitorsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public final List getRefusedVisitors() {
        return (List) refusedVisitorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
    }

    public static final Unit onEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean isReady() {
        return INSTANCE.getShowHud();
    }

    public static final boolean isReadyPrimary() {
        return VisitorServiceTask.INSTANCE.isRunning();
    }

    public static final Unit runCallback() {
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final Unit runCallbackPrimary() {
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
        return Unit.INSTANCE;
    }

    public static final class VisitorsHudComposables {
        public static final VisitorsMacroFeature.VisitorsHudComposables INSTANCE;
        public static Function2 function;

        static {
            INSTANCE = new VisitorsMacroFeature.VisitorsHudComposables();
            function = ComposableLambdaKt.composableLambdaInstance(
                1623213106,
                false,
                (Function2) (composer, number) -> VisitorsMacroFeature.VisitorsHudComposables.composeContent(
                    (Composer) composer,
                    ((Number) number).intValue()
                )
            );
        }

        public static final Unit composeContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                VisitorsHudView.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getFunction() {
            return function;
        }
    }
}
