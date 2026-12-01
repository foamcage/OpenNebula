package zip.nebula.client.ui.widget.core;

import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.SettingUiState;


public final class NumberRangeSettingDescriptor extends SettingUiState {
   public final Number number;
   public final Number primaryNumber;
   public final int count;
   public static final int STABILITY_FLAGS = 8;

   public final Number getNumber() {
      return this.number;
   }

   public final int getCount() {
      return this.count;
   }

   public NumberRangeSettingDescriptor(RangeSliderSetting rangeSliderSetting) {
      super(rangeSliderSetting, null);
      this.number = rangeSliderSetting.getMinValue();
      this.primaryNumber = rangeSliderSetting.getMaxValue();
      this.count = rangeSliderSetting.getDecimalPlaces();
   }

   public final Number getPrimaryNumber() {
      return this.primaryNumber;
   }
}
