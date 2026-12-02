package zip.nebula.client.feature.debug;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.dev.ExampleModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.widget.core.HelloWorldPreview;
import zip.nebula.client.util.player.InputController;


public final class ExampleMacroFeature extends MacroBase implements FeatureBase {

    public static final ExampleMacroFeature INSTANCE = new ExampleMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(ExampleMacroFeature.class, "exampleHud", "getExampleHud()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
            INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final KeybindSetting toggleExampleMacroSetting = FeatureBase.keybindSettingWithDefaults(
            INSTANCE,
            InputController.INSTANCE.getKeyFromCode(-1),
            "Toggle Example Macro",
            null,
            (Function1) boolVal -> ExampleMacroFeature.onToggleKeyPressed(((Boolean) boolVal).booleanValue()),
            null,
            null,
            52,
            null);
    public static final ToggleSetting exampleHudSetting = FeatureBase.booleanSettingWithDefaults(
            INSTANCE, false, "Example HUD Toggle", null, null, null, 28, null);
    public static final List HUD_ELEMENTS = CollectionsKt.listOf(
            new HudPanelEntry(
                    "Example HUD",
                    (Function0) ExampleMacroFeature::isHudVisible,
                    ExampleMacroHudComposable.INSTANCE.getComposableContent()));

    public ExampleMacroFeature() {
        super("Example Macro", ExampleModule.INSTANCE, null, 0L, 12, null);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleExampleMacroSetting;
    }

    public boolean getExampleHud() {
        return (Boolean) exampleHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public List getFeatureSettings() {
        return HUD_ELEMENTS;
    }

    @Override
    public boolean onEnable() {
        return true;
    }

    @Override
    public void onDisable() {
    }

    public static Unit onToggleKeyPressed(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static boolean isHudVisible() {
        return INSTANCE.getExampleHud();
    }

    public static final class ExampleMacroHudComposable {

        public static final ExampleMacroHudComposable INSTANCE = new ExampleMacroHudComposable();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
                -1126398463,
                false,
                (Function2) (composer, number) -> renderContent((Composer) composer, ((Number) number).intValue()));

        public Function2 getComposableContent() {
            return composableContent;
        }

        public static Unit renderContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                HelloWorldPreview.renderPreview(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
