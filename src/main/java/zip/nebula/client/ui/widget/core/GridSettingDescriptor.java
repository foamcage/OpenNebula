package zip.nebula.client.ui.widget.core;

import java.util.Set;
import zip.nebula.client.config.setting.GridIntArraySetting;
import zip.nebula.client.config.setting.SettingUiState;

public final class GridSettingDescriptor extends SettingUiState {
   public final String[] textArray;
   public final int count;
   public final int primaryCount;
   public final Set itemSet;
   public static final int STABILITY_FLAGS = 8;

   public final Set getItemSet() {
      return this.itemSet;
   }

   public GridSettingDescriptor(GridIntArraySetting gridIntArraySetting) {
      super(gridIntArraySetting, null);
      this.textArray = gridIntArraySetting.getCellLabels();
      this.count = gridIntArraySetting.getColumns();
      this.primaryCount = gridIntArraySetting.getRows();
      this.itemSet = gridIntArraySetting.getDisabledCells();
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final int getCount() {
      return this.count;
   }

   public final String[] getTextArray() {
      return this.textArray;
   }
}
