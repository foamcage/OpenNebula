package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.config.setting.ToggleSetting;


public final class BooleanSettingState extends SettingUiState {
   public static final int COMPOSE_STABILITY = 8;

   public BooleanSettingState(ToggleSetting toggleSetting) {
      super(toggleSetting, null);
   }
}
