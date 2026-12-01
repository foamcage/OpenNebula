package zip.nebula.client.ui.widget.core;

import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class RouteSettingDescriptor extends SettingUiState {
   public final RouteOptionSetting routeSetting;

   public RouteSettingDescriptor(RouteOptionSetting routeSetting2) {
      super(routeSetting2, null);
      this.routeSetting = routeSetting2;
   }

   public final RouteOptionSetting getRoute() {
      return this.routeSetting;
   }
}
