package zip.nebula.client.ui.widget.core;

import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.config.setting.TextSetting;


public final class StringSettingState extends SettingUiState {
   public final int maxLength;
   public static final int COMPOSE_STABILITY = 8;

   public final int getMaxLength() {
      return this.maxLength;
   }

   public StringSettingState(TextSetting textSetting) {
      super(textSetting, null);
      this.maxLength = textSetting.getMaxLength();
   }
}
