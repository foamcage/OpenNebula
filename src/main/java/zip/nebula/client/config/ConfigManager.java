package zip.nebula.client.config;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.NebulaRuntime;
public final class ConfigManager {
   public final String configName;
   public final File baseDir;
   public final File configFile;
   public final Set categories;
   public static final int STABILITY_FLAGS;


   public final void loadConfig() {
      if (this.configFile == null || !this.configFile.isFile()) {
         return;
      }

      try {
         String raw = Files.readString(this.configFile.toPath(), StandardCharsets.UTF_8);
         if (raw == null || raw.isBlank()) {
            return;
         }

         Json json = NebulaRuntime.getJSON();
         JsonObject root = (JsonObject)json.decodeFromString(JsonObject.Companion.serializer(), raw);
         if (root == null) {
            return;
         }

         for (Object item : this.categories) {
            SettingCategory category = (SettingCategory)item;
            JsonElement catElem = root.get(category.getCategoryName());
            if (catElem instanceof JsonObject catObj) {
               category.deserializeSettingsJson(catObj);
            }
         }
      } catch (Throwable t) {
         NebulaClient.LOGGER.error("Failed to load config '{}'", this.configName, t);
      }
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

   public final boolean saveConfig() {
      try {
         if (this.baseDir != null && !this.baseDir.exists()) {
            this.baseDir.mkdirs();
         }

         LinkedHashMap<String, JsonElement> rootMap = new LinkedHashMap<>();

         for (Object item : this.categories) {
            SettingCategory category = (SettingCategory)item;
            JsonObject serialized = category.serializeSettingsJson();
            if (serialized != null) {
               rootMap.put(category.getCategoryName(), serialized);
            }
         }

         JsonObject root = new JsonObject(rootMap);
         Json json = NebulaRuntime.getJSON();
         String encoded = json.encodeToString(JsonObject.Companion.serializer(), root);
         Path target = this.configFile.toPath();
         Path parent = target.getParent();
         if (parent != null) {
            Files.createDirectories(parent);
         }

         Path temp = target.resolveSibling(this.configFile.getName() + ".tmp");
         Files.writeString(temp, encoded, StandardCharsets.UTF_8);
         try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (Throwable ignored) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
         }

         return true;
      } catch (Throwable t) {
         NebulaClient.LOGGER.error("Failed to save config '{}'", this.configName, t);
         return false;
      }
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
