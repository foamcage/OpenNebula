package zip.nebula.client.ui.compose.runtime;

import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.SnapshotIntStateKt;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.SettingUiState;

public final class InfoSettingState extends SettingUiState {
   public final ActionSetting infoSetting;
   public final MutableIntState refreshRevision;
   public static final int COMPOSE_STABILITY = 8;

   private void setRefreshRevision(int idx) {
      MutableIntState refreshRevision2 = this.refreshRevision;
      refreshRevision2.setIntValue(idx);
   }

   public final String getDisplayText() {
      this.getRefreshRevision();
      return (String)this.infoSetting.getActionCallback().invoke();
   }

   private int getRefreshRevision() {
      IntState refreshRevision2 = this.refreshRevision;
      return refreshRevision2.getIntValue();
   }

   public final void refresh() {
      int refreshRevision2 = this.getRefreshRevision();
      this.setRefreshRevision(refreshRevision2 + 1);
   }

   public InfoSettingState(ActionSetting infoSetting2) {
      super(infoSetting2, null);
      this.infoSetting = infoSetting2;
      this.refreshRevision = SnapshotIntStateKt.mutableIntStateOf(0);
   }
}
