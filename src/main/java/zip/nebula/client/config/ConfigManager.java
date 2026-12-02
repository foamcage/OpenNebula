package zip.nebula.client.config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
    public static final int STABILITY_FLAGS = 8;

    public final String configName;
    public final File baseDir;
    public final File configFile;
    public final Set categories;

    public ConfigManager(String configName) {
        this.configName = configName;
        String relativeDir = Objects.equals(this.configName, "Client") ? "." : this.configName;
        this.baseDir = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), relativeDir);
        this.configFile = FilesKt.resolve(this.baseDir, "config.json");
        this.categories = new LinkedHashSet();
    }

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
            JsonObject root = (JsonObject) json.decodeFromString(JsonObject.Companion.serializer(), raw);
            if (root == null) {
                return;
            }

            for (Object item : this.categories) {
                SettingCategory category = (SettingCategory) item;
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

    public final SettingCategory findCategory(String name) {
        for (Object item : this.categories) {
            SettingCategory category = (SettingCategory) item;
            if (Objects.equals(category.getCategoryName(), name)) {
                return category;
            }
        }
        return null;
    }

    public final SettingCategory getOrCreateCategory(String name, Function0 action) {
        SettingCategory existing = this.findCategory(name);
        return existing != null ? existing : new SettingCategory(this, name, action);
    }

    public final boolean saveConfig() {
        try {
            if (this.baseDir != null && !this.baseDir.exists()) {
                this.baseDir.mkdirs();
            }

            LinkedHashMap<String, JsonElement> rootMap = new LinkedHashMap<>();
            for (Object item : this.categories) {
                SettingCategory category = (SettingCategory) item;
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
            moveConfigAtomically(temp, target);
            return true;
        } catch (Throwable t) {
            NebulaClient.LOGGER.error("Failed to save config '{}'", this.configName, t);
            return false;
        }
    }

    private static void moveConfigAtomically(Path temp, Path target) throws IOException {
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicEx) {
            NebulaClient.INSTANCE.getLOGGER().debug("Atomic config move unsupported, falling back to standard replace", atomicEx);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static final boolean defaultCategoryNotHidden() {
        return false;
    }

    public static SettingCategory getOrCreateCategoryWithDefaults(
        ConfigManager configManager,
        String name,
        Function0 action,
        int mask,
        Object marker
    ) {
        if ((mask & 2) != 0) {
            action = ConfigManager::defaultCategoryNotHidden;
        }
        return configManager.getOrCreateCategory(name, action);
    }

    public final String getConfigName() {
        return this.configName;
    }

    public final File getBaseDir() {
        return this.baseDir;
    }
}
