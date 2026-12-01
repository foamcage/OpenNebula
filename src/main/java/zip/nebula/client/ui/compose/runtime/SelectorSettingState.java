package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class SelectorSettingState extends SettingUiState {
   public static final int COMPOSE_STABILITY = 8;

   public SelectorSettingState(DropdownSetting dropdownSetting) {
      super(dropdownSetting, null);
   }

   public final String[] getOptions() {
      return ((DropdownSetting)this.getSetting()).getText();
   }
}
