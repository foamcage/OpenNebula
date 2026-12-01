package zip.nebula.client.feature.debug;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.ExampleModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.widget.core.HelloWorldPreview;
import zip.nebula.client.util.player.InputController;

public final class ExampleMacroFeature extends MacroBase implements FeatureBase {
   public static final ExampleMacroFeature INSTANCE = new ExampleMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{new PropertyReference1Impl(ExampleMacroFeature.class, "exampleHud", "getExampleHud()Z", 0)};
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleExampleMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Example Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> ExampleMacroFeature.onToggleKeyPressed(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final ToggleSetting exampleHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Example HUD Toggle", null, null, null, 28, null);
   public static final List HUD_ELEMENTS = CollectionsKt.listOf(
      new HudPanelEntry("Example HUD", ((kotlin.jvm.functions.Function0) ExampleMacroFeature::isHudVisible), ExampleMacroFeature.ExampleMacroHudComposable.INSTANCE.getComposableContent())
   );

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

   public final boolean getExampleHud() {
      return (Boolean)exampleHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public List getFeatureSettings() {
      return HUD_ELEMENTS;
   }

   @Override
   public boolean onEnable() {
      return false;
   }

   @Override
   public void onDisable() {
   }

















   public static final Unit onToggleKeyPressed(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public static final boolean isHudVisible() {
      return INSTANCE.getExampleHud();
   }

public final static class ExampleMacroHudComposable {
      public static final ExampleMacroFeature.ExampleMacroHudComposable INSTANCE;
      public static Function2 composableContent;


      public final Function2 getComposableContent() {
         return composableContent;
      }


      static {

         INSTANCE = new ExampleMacroFeature.ExampleMacroHudComposable();
         composableContent = ComposableLambdaKt.composableLambdaInstance(-1126398463, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ExampleMacroFeature.ExampleMacroHudComposable.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            HelloWorldPreview.renderPreview(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
