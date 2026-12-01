package zip.nebula.client.ui.widget.core;

import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.config.setting.StringListSetting;


public final class StringListSettingState extends SettingUiState {
   public final int minEntries;
   public final int maxEntries;
   public static final int STABILITY_FLAGS = 8;

   public final int getMaxEntries() {
      return this.maxEntries;
   }

   public StringListSettingState(StringListSetting stringListSetting) {
      super(stringListSetting, null);
      this.minEntries = stringListSetting.getCount();
      this.maxEntries = stringListSetting.getPrimaryCount();
   }

   public final int getMinEntries() {
      return this.minEntries;
   }
}
