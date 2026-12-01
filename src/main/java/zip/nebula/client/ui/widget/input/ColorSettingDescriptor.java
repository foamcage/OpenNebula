package zip.nebula.client.ui.widget.input;

import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class ColorSettingDescriptor extends SettingUiState {
   public static final int STABILITY_FLAGS = 8;

   public ColorSettingDescriptor(ColorSetting colorSetting) {
      super(colorSetting, null);
   }
}
