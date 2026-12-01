package zip.nebula.client.config.setting;

import java.util.List;

public final class PriorityListSettingState extends SettingUiState {
   public final String[] optionLabels;
   public final List optionIcons;
   public static final int COMPOSE_STABILITY = 8;

   public final String[] getOptionLabels() {
      return this.optionLabels;
   }

   public PriorityListSettingState(MultiSelectSetting multiSelectSetting) {
      super(multiSelectSetting, null);
      this.optionLabels = multiSelectSetting.getOptionLabels();
      this.optionIcons = multiSelectSetting.getOptionMetadata();
   }

   public final List getOptionIcons() {
      return this.optionIcons;
   }
}
