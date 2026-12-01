package zip.nebula.client.ui.widget.core;

import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class ForgeSetupSettingState extends SettingUiState {
   public static final int STABILITY_FLAGS = 8;

   public ForgeSetupSettingState(ItemFilterSetting itemFilterSetting) {
      super(itemFilterSetting, null);
   }
}
