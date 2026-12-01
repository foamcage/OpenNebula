package zip.nebula.client.ui.widget.core;

import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPriorityOrderSetting;


public final class SlotListSettingState extends SettingUiState {
   public final String[] slotLabels;
   public final int minSlotIndex;
   public final int maxSlotIndex;
   public final int columns;
   public final String emptyLabel;
   public static final int STABILITY_FLAGS = 8;

   public final String getEmptyLabel() {
      return this.emptyLabel;
   }

   public SlotListSettingState(MineshaftPriorityOrderSetting mineshaftPriorityOrderSetting) {
      super(mineshaftPriorityOrderSetting, null);
      this.slotLabels = mineshaftPriorityOrderSetting.getTextArray();
      this.minSlotIndex = mineshaftPriorityOrderSetting.getCount();
      this.maxSlotIndex = mineshaftPriorityOrderSetting.getSecondaryCount();
      this.columns = mineshaftPriorityOrderSetting.getAltCount();
      this.emptyLabel = mineshaftPriorityOrderSetting.getText();
   }

   public final String[] getSlotLabels() {
      return this.slotLabels;
   }

   public final int getMaxSlotIndex() {
      return this.maxSlotIndex;
   }

   public final int getColumns() {
      return this.columns;
   }

   public final int getMinSlotIndex() {
      return this.minSlotIndex;
   }
}
