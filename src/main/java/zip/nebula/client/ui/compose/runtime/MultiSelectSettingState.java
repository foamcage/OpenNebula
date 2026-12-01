package zip.nebula.client.ui.compose.runtime;

import java.util.List;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.SettingUiState;

public final class MultiSelectSettingState extends SettingUiState {
   public final String[] optionLabels;
   public final List optionMetadata;
   public static final int COMPOSE_STABILITY = 8;

   public final String[] getOptionLabels() {
      return this.optionLabels;
   }

   public MultiSelectSettingState(OrderableMultiSelectSetting orderableMultiSelectSetting) {
      super(orderableMultiSelectSetting, null);
      this.optionLabels = orderableMultiSelectSetting.getOptionLabels();
      this.optionMetadata = orderableMultiSelectSetting.getOptionMetadata();
   }

   public final List getOptionMetadata() {
      return this.optionMetadata;
   }
}
