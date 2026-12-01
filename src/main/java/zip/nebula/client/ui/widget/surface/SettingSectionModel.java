package zip.nebula.client.ui.widget.surface;

import androidx.compose.runtime.Composer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;

import zip.nebula.client.ui.widget.core.SettingWidgetFactory;
public final class SettingSectionModel {
   public final SettingCategory settingCategory;
   public final String text;
   public final List items;
   public static final int STABILITY_FLAGS = SettingCategory.STABILITY_FLAGS;

   public final List getItems() {
      Iterable items2 = this.items;
      Collection list = new ArrayList();

      for (Object item : items2) {
         SettingUiState settingUiState = (SettingUiState)item;
         if (!settingUiState.getSetting().isHidden()) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public final List getItemsAlt() {
      return this.items;
   }

   public final SettingCategory getSettingCategory() {
      return this.settingCategory;
   }

   public final List rememberUiValue(Composer composer, int idx) {
      composer.startReplaceGroup(-294592847);
      Iterable items2 = this.items;

      for (Object item : items2) {
         SettingUiState settingUiState = (SettingUiState)item;
         settingUiState.observeAsState(composer, 0).getValue();
      }

      composer.endReplaceGroup();
      return this.items;
   }

   public final boolean isState() {
      return !this.settingCategory.isStateFallback() && !this.getItems().isEmpty();
   }

   public final String getText() {
      return this.text;
   }

   public SettingSectionModel(SettingCategory settingCategory2) {
      this.settingCategory = settingCategory2;
      this.text = this.settingCategory.getCategoryName();
      Iterable settings = this.settingCategory.getSettings();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(settings, 10));

      for (Object item : settings) {
         Setting setting = (Setting)item;
         list.add(SettingWidgetFactory.createWidgetModel(setting));
      }

      this.items = (List)list;
   }
}
