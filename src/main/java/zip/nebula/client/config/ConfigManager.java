package zip.nebula.client.config;

import java.io.File;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.SettingCategory;
public final class ConfigManager {
   public final String configName;
   public final File baseDir;
   public final File configFile;
   public final Set categories;
   public static final int STABILITY_FLAGS;


   public final boolean loadConfig() {
      return false;
   }

   public final Set getCategories() {
      return this.categories;
   }

   public final SettingCategory findCategory(String str) {
      Iterable categories2 = this.categories;
      Iterator it = categories2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            SettingCategory settingCategory = (SettingCategory)item;
            if (!Objects.equals(settingCategory.getCategoryName(), str)) {
               continue;
            }

            obj = item;
            break;
         }

      return (SettingCategory)obj;
   }

   public final SettingCategory getOrCreateCategory(String str, Function0 action) {
      SettingCategory settingCategory = this.findCategory(str);
      if (settingCategory == null) {
         settingCategory = new SettingCategory(this, str, action);
      }

      return settingCategory;
   }

   public final void saveConfig() {
   }


   public static final boolean defaultCategoryNotHidden() {
      return false;
   }

   public ConfigManager(String configName2) {
      this.configName = configName2;
      this.baseDir = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), Objects.equals(this.configName, "Client") ? "." : this.configName);
      this.configFile = FilesKt.resolve(this.baseDir, "config.json");
      this.categories = new LinkedHashSet();
   }

   static {
      STABILITY_FLAGS = 8;
   }

public static SettingCategory getOrCreateCategoryWithDefaults(ConfigManager configManager, String str, Function0 action, int idx, Object obj) {
      if ((idx & 2) != 0) {
         action = ((kotlin.jvm.functions.Function0) ConfigManager::defaultCategoryNotHidden);
      }

      return configManager.getOrCreateCategory(str, action);
   }

   public final String getConfigName() {
      return this.configName;
   }

   public final File getBaseDir() {
      return this.baseDir;
   }
}
