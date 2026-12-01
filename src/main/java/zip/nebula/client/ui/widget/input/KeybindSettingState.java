package zip.nebula.client.ui.widget.input;

import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class KeybindSettingState extends SettingUiState {
   public static final int COMPOSE_STABILITY = 8;

   public KeybindSettingState(KeybindSetting keybindSetting) {
      super(keybindSetting, null);
   }
}
