package zip.nebula.client.ui.screen.settings;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.widget.surface.SettingHeaderTag;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class ModuleNavigationState {
   public final MutableState selectedModuleState = ComposeStateUtils.mutableStateOf(null);
   public final MutableState selectedCategoryState = ComposeStateUtils.mutableStateOf(null);
   public final MutableState categoryScrollRequestState = ComposeStateUtils.mutableStateOf(null);
   public final SnapshotStateMap activeGroupByModule = SnapshotStateKt.mutableStateMapOf();
   public Setting pendingFocusSetting;
   public static final int COMPOSE_STABILITY = 8;

   private void setCategoryScrollRequest(SettingHeaderTag settingHeaderTag) {
      MutableState categoryScrollRequestState2 = this.categoryScrollRequestState;
      categoryScrollRequestState2.setValue(settingHeaderTag);
   }

   public final Setting consumePendingFocusSetting() {
      Setting pendingFocusSetting2 = this.pendingFocusSetting;
      this.pendingFocusSetting = null;
      return pendingFocusSetting2;
   }

   private void setSelectedModule(ModuleBase moduleBase) {
      MutableState selectedModuleState2 = this.selectedModuleState;
      selectedModuleState2.setValue(moduleBase);
   }

   public final void setSelectedCategory(String str) {
      MutableState selectedCategoryState2 = this.selectedCategoryState;
      selectedCategoryState2.setValue(str);
   }

   public static void openModuleDefault(ModuleNavigationState moduleNavigationState, ModuleBase moduleBase, Setting setting, int idx, Object obj) {
      if ((idx & 2) != 0) {
         setting = null;
      }

      moduleNavigationState.openModule(moduleBase, setting);
   }

   public final String getSelectedCategory() {
      androidx.compose.runtime.State selectedCategoryState2 = this.selectedCategoryState;
      return (String)selectedCategoryState2.getValue();
   }

   public final SettingHeaderTag getCategoryScrollRequest() {
      androidx.compose.runtime.State categoryScrollRequestState2 = this.categoryScrollRequestState;
      return (SettingHeaderTag)categoryScrollRequestState2.getValue();
   }

   public final String getActiveGroup(ModuleBase moduleBase) {
      return (String)this.activeGroupByModule.get(moduleBase.getModuleName());
   }

   public final void openModule(ModuleBase moduleBase, Setting pendingFocusSetting2) {
      this.setSelectedModule(moduleBase);
      this.setSelectedCategory(moduleBase.getCategoryName());
      this.pendingFocusSetting = pendingFocusSetting2;
   }

   public final void setActiveGroup(ModuleBase moduleBase, String str) {
      this.activeGroupByModule.put(moduleBase.getModuleName(), str);
   }

   public final void scrollToCategory(String str) {
      this.setSelectedCategory(str);
      this.setCategoryScrollRequest(new SettingHeaderTag(str));
   }

   public final ModuleBase getSelectedModule() {
      androidx.compose.runtime.State selectedModuleState2 = this.selectedModuleState;
      return (ModuleBase)selectedModuleState2.getValue();
   }

   public final void closeModule() {
      this.setSelectedModule(null);
   }
}
