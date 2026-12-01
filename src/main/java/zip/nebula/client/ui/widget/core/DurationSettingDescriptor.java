package zip.nebula.client.ui.widget.core;

import kotlin.time.DurationUnit;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.config.setting.SliderSetting;

public final class DurationSettingDescriptor extends SettingUiState {
   public final Number number;
   public final Number primaryNumber;
   public final int count;
   public final DurationUnit durationUnit;
   public static final int STABILITY_FLAGS = 8;

   public final DurationUnit getDurationUnit() {
      return this.durationUnit;
   }

   public final int getCount() {
      return this.count;
   }

   public final Number getPrimaryNumber() {
      return this.primaryNumber;
   }

   public final Number getNumber() {
      return this.number;
   }

   public DurationSettingDescriptor(SliderSetting sliderSetting) {
      super(sliderSetting, null);
      this.number = sliderSetting.getMinValue();
      this.primaryNumber = sliderSetting.getMaxValue();
      this.count = sliderSetting.getDecimalPlaces();
      this.durationUnit = sliderSetting.getDurationUnit();
   }
}
