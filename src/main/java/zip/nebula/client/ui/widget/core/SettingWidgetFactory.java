package zip.nebula.client.ui.widget.core;

import androidx.compose.runtime.Composer;
import kotlin.NoWhenBranchMatchedException;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.PriorityListSettingState;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPriorityOrderSetting;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.compose.runtime.InfoSettingState;
import zip.nebula.client.ui.compose.runtime.MultiSelectSettingState;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.widget.input.ColorSettingDescriptor;
import zip.nebula.client.ui.widget.input.KeybindSettingState;
import zip.nebula.client.ui.widget.surface.BannerSettingState;
public final class SettingWidgetFactory {
   public static final SettingUiState createWidgetModel(Setting setting) {
      return switch ((Object) (setting)) {
         case zip.nebula.client.config.setting.ToggleSetting _ -> (SettingUiState)(new BooleanSettingState((ToggleSetting)setting));
         case zip.nebula.client.config.setting.SliderSetting _ -> (SettingUiState)(new DurationSettingDescriptor((SliderSetting)setting));
         case zip.nebula.client.config.setting.RangeSliderSetting _ -> (SettingUiState)(new NumberRangeSettingDescriptor((RangeSliderSetting)setting));
         case zip.nebula.client.config.setting.RouteOptionSetting _ -> (SettingUiState)(new RouteSettingDescriptor((RouteOptionSetting)setting));
         case zip.nebula.client.config.setting.TextSetting _ -> (SettingUiState)(new StringSettingState((TextSetting)setting));
         case zip.nebula.client.config.setting.StringListSetting _ -> (SettingUiState)(new StringListSettingState((StringListSetting)setting));
         case zip.nebula.client.config.setting.CustomPlanSetting _ -> (SettingUiState)(new HotmPlanSettingState((CustomPlanSetting)setting));
         case zip.nebula.client.config.setting.ItemFilterSetting _ -> (SettingUiState)(new ForgeSetupSettingState((ItemFilterSetting)setting));
         case zip.nebula.client.config.setting.DropdownSetting _ -> (SettingUiState)(new SelectorSettingState((DropdownSetting)setting));
         case zip.nebula.client.config.setting.OrderableMultiSelectSetting _ -> (SettingUiState)(new MultiSelectSettingState((OrderableMultiSelectSetting)setting));
         case zip.nebula.client.config.setting.MultiSelectSetting _ -> (SettingUiState)(new PriorityListSettingState((MultiSelectSetting)setting));
         case zip.nebula.client.config.setting.GridIntArraySetting _ -> (SettingUiState)(new GridSettingDescriptor((GridIntArraySetting)setting));
         case zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPriorityOrderSetting _ -> (SettingUiState)(new SlotListSettingState((MineshaftPriorityOrderSetting)setting));
         case zip.nebula.client.config.setting.KeybindSetting _ -> (SettingUiState)(new KeybindSettingState((KeybindSetting)setting));
         case zip.nebula.client.config.setting.ColorSetting _ -> (SettingUiState)(new ColorSettingDescriptor((ColorSetting)setting));
         case zip.nebula.client.config.setting.ActionSetting _ -> (SettingUiState)(new InfoSettingState((ActionSetting)setting));
         case zip.nebula.client.config.setting.BannerSetting _ -> (SettingUiState)(new BannerSettingState((BannerSetting)setting));
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final SettingChangeTracker rememberModuleSettingsState(ConfigManager configManager, Composer composer, int idx) {
      boolean flag = (idx & 14 ^ 6) > 4 && composer.changed(configManager) || (idx & 6) == 4;
      Object remembered = ComposeStateUtils.remember(composer, flag, () -> new SettingChangeTracker(configManager));

      return (SettingChangeTracker)remembered;
   }
}
