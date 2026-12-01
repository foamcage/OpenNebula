package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.config.setting.CustomPlanSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class HotmPlanSettingState extends SettingUiState {
   public static final int COMPOSE_STABILITY = 8;

   public HotmPlanSettingState(CustomPlanSetting customPlanSetting) {
      super(customPlanSetting, null);
   }
}
