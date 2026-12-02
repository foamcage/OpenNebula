package zip.nebula.client.config.sharing;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.sharing.ConfigSharingUi.ImportSettingKey;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class ConfigSharingCodec {
    private ConfigSharingCodec() {
    }

    static boolean isShareableSetting(Setting setting, boolean includeKeybinds) {
        return (includeKeybinds || !(setting instanceof KeybindSetting))
            && !(setting instanceof ActionSetting)
            && !(setting instanceof BannerSetting);
    }

    static List<ConfigManager> resolveAccessibleManagers() {
        List<ConfigManager> managers = new ArrayList<>();
        managers.add(ClientGeneralSettings.INSTANCE.getClient());
        for (Object item : ModuleRegistry.INSTANCE.getREGISTERED_MODULES()) {
            ModuleBase module = (ModuleBase) item;
            if (module.isAccessible()) {
                managers.add(module.getConfigManager());
            }
        }
        return managers;
    }

    static Map<String, ConfigManager> buildManagerLookup() {
        List<ConfigManager> managers = resolveAccessibleManagers();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(managers, 10)), 16);
        Map<String, ConfigManager> lookup = new LinkedHashMap<>(capacity);
        for (ConfigManager manager : managers) {
            lookup.put(manager.getConfigName(), manager);
        }
        return lookup;
    }

    static Map<ImportSettingKey, Setting> buildSettingLookup(ConfigPayload payload, Map managerLookup) {
        Map<ImportSettingKey, Setting> builder = MapsKt.createMapBuilder();
        for (Object modEntryObj : payload.getM().entrySet()) {
            Map.Entry modEntry = (Map.Entry) modEntryObj;
            String moduleName = (String) modEntry.getKey();
            ConfigManager manager = (ConfigManager) managerLookup.get(moduleName);
            if (manager == null) {
                continue;
            }
            collectModuleSettings(builder, moduleName, manager, (Map) modEntry.getValue());
        }
        return MapsKt.build(builder);
    }

    private static void collectModuleSettings(
        Map<ImportSettingKey, Setting> target,
        String moduleName,
        ConfigManager manager,
        Map categoriesMap
    ) {
        for (Object catEntryObj : categoriesMap.entrySet()) {
            Map.Entry catEntry = (Map.Entry) catEntryObj;
            String categoryName = (String) catEntry.getKey();
            SettingCategory category = manager.findCategory(categoryName);
            if (category == null) {
                continue;
            }
            Map settingsMap = (Map) catEntry.getValue();
            for (Object settingNameObj : settingsMap.keySet()) {
                String settingName = (String) settingNameObj;
                Setting setting = category.resolveSetting(settingName);
                if (setting != null && isShareableSetting(setting, true)) {
                    target.put(new ImportSettingKey(moduleName, categoryName, settingName), setting);
                }
            }
        }
    }

    static void toggleAllKeys(Map selectionMap, Collection keys) {
        boolean allChecked = areAllKeysChecked(selectionMap, keys);
        boolean nextValue = !allChecked;
        for (Object item : keys) {
            ImportSettingKey key = (ImportSettingKey) item;
            selectionMap.put(key, nextValue);
        }
    }

    private static boolean areAllKeysChecked(Map selectionMap, Collection keys) {
        if (keys.isEmpty()) {
            return false;
        }
        for (Object item : keys) {
            if (!Objects.equals(selectionMap.get(item), true)) {
                return false;
            }
        }
        return true;
    }

    static ConfigPayload filterSelectedPayload(ConfigPayload payload, Set selectedKeys, boolean includeKeybinds) {
        Map<ImportSettingKey, Setting> settingLookup = buildSettingLookup(payload, buildManagerLookup());
        Set<ImportSettingKey> allowedKeys = new LinkedHashSet<>();
        for (Map.Entry<ImportSettingKey, Setting> entry : settingLookup.entrySet()) {
            if (isShareableSetting(entry.getValue(), includeKeybinds)) {
                allowedKeys.add(entry.getKey());
            }
        }

        Map<String, Map<String, Map<String, byte[]>>> filteredModules = new LinkedHashMap<>();
        for (Object modObj : payload.getM().entrySet()) {
            Map.Entry modEntry = (Map.Entry) modObj;
            String moduleName = (String) modEntry.getKey();
            Map<String, Map<String, byte[]>> filteredCategories = filterModuleCategories(
                moduleName,
                (Map) modEntry.getValue(),
                selectedKeys,
                allowedKeys
            );
            if (!filteredCategories.isEmpty()) {
                filteredModules.put(moduleName, filteredCategories);
            }
        }
        return new ConfigPayload((Map) filteredModules);
    }

    private static Map<String, Map<String, byte[]>> filterModuleCategories(
        String moduleName,
        Map categoriesMap,
        Set selectedKeys,
        Set<ImportSettingKey> allowedKeys
    ) {
        Map<String, Map<String, byte[]>> filteredCategories = new LinkedHashMap<>();
        for (Object catObj : categoriesMap.entrySet()) {
            Map.Entry catEntry = (Map.Entry) catObj;
            String categoryName = (String) catEntry.getKey();
            Map settingsMap = (Map) catEntry.getValue();
            Map<String, byte[]> filteredSettings = new LinkedHashMap<>();

            for (Object setObj : settingsMap.entrySet()) {
                Map.Entry setEntry = (Map.Entry) setObj;
                String settingName = (String) setEntry.getKey();
                ImportSettingKey key = new ImportSettingKey(moduleName, categoryName, settingName);
                if (selectedKeys.contains(key) && allowedKeys.contains(key)) {
                    filteredSettings.put(settingName, (byte[]) setEntry.getValue());
                }
            }
            if (!filteredSettings.isEmpty()) {
                filteredCategories.put(categoryName, filteredSettings);
            }
        }
        return filteredCategories;
    }

    static int countExportableSettings(ConfigManager manager, boolean includeKeybinds) {
        int count = 0;
        for (Object catObj : manager.getCategories()) {
            SettingCategory category = (SettingCategory) catObj;
            for (Object setObj : category.getSettings()) {
                Setting setting = (Setting) setObj;
                if (isShareableSetting(setting, includeKeybinds) && setting.encodeToBytes() != null) {
                    count++;
                }
            }
        }
        return count;
    }

    static void exportSelectedSettings(List managers, boolean includeKeybinds) {
        try {
            LinkedHashMap<String, Map<String, Map<String, byte[]>>> modulesMap = new LinkedHashMap<>();
            int exportedCount = 0;

            for (Object item : managers) {
                ConfigManager manager = (ConfigManager) item;
                LinkedHashMap<String, Map<String, byte[]>> catsMap = new LinkedHashMap<>();
                exportedCount += encodeManagerCategories(manager, includeKeybinds, catsMap);
                if (!catsMap.isEmpty()) {
                    modulesMap.put(manager.getConfigName(), catsMap);
                }
            }

            if (exportedCount == 0) {
                NebulaChatLogger.processTextPrimary("Config", "No settings selected to export.");
                return;
            }

            byte[] cborBytes = NebulaRuntime.getCBOR().encodeToByteArray(
                ConfigPayload.COMPANION.createSerializer(),
                new ConfigPayload(modulesMap)
            );
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
                gzip.write(cborBytes);
            }

            String shareCode = "NEBULA:" + Base64.getUrlEncoder().withoutPadding().encodeToString(baos.toByteArray());
            MinecraftAccessor.getInstance().keyboardHandler.setClipboard(shareCode);
            NebulaChatLogger.processTextAlternate("Config", "Exported " + exportedCount + " settings to clipboard.");
        } catch (Throwable t) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to export config", t);
            NebulaChatLogger.processTextPrimary("Config", "Failed to export config: " + t.getMessage());
        }
    }

    private static int encodeManagerCategories(
        ConfigManager manager,
        boolean includeKeybinds,
        Map<String, Map<String, byte[]>> catsMap
    ) {
        int encodedSettings = 0;
        for (Object catItem : manager.getCategories()) {
            SettingCategory category = (SettingCategory) catItem;
            LinkedHashMap<String, byte[]> settingsMap = new LinkedHashMap<>();
            for (Object setItem : category.getSettings()) {
                Setting setting = (Setting) setItem;
                if (!isShareableSetting(setting, includeKeybinds)) {
                    continue;
                }
                try {
                    byte[] encoded = setting.encodeToBytes();
                    if (encoded != null) {
                        settingsMap.put(setting.getName(), encoded);
                        encodedSettings++;
                    }
                } catch (Exception ex) {
                    NebulaClient.INSTANCE.getLOGGER().debug("Skipping unencodable setting '{}'", setting.getName(), ex);
                }
            }
            if (!settingsMap.isEmpty()) {
                catsMap.put(category.getCategoryName(), settingsMap);
            }
        }
        return encodedSettings;
    }

    static Object decodeConfigSharePayload(String rawInput) {
        try {
            if (rawInput == null || rawInput.isBlank()) {
                return KotlinResultUtils.of(ResultKt.createFailure(new IllegalArgumentException("Empty config string")));
            }

            String trimmed = rawInput.trim();
            if (trimmed.startsWith("NEBULA:")) {
                trimmed = trimmed.substring("NEBULA:".length()).trim();
            }

            byte[] raw = decodeBase64Flexible(trimmed);
            byte[] cborBytes = decompressIfGzipped(raw);
            ConfigPayload payload = (ConfigPayload) NebulaRuntime.getCBOR()
                .decodeFromByteArray(ConfigPayload.COMPANION.createSerializer(), cborBytes);
            return KotlinResultUtils.of(payload);
        } catch (Throwable t) {
            return KotlinResultUtils.of(ResultKt.createFailure(t));
        }
    }

    private static byte[] decodeBase64Flexible(String encoded) {
        try {
            return Base64.getUrlDecoder().decode(encoded);
        } catch (IllegalArgumentException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("URL Base64 decode failed, trying standard Base64", ex);
            return Base64.getDecoder().decode(encoded);
        }
    }

    private static byte[] decompressIfGzipped(byte[] raw) throws java.io.IOException {
        if (raw.length >= 2 && (raw[0] & 0xFF) == 0x1F && (raw[1] & 0xFF) == 0x8B) {
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(raw))) {
                return gzip.readAllBytes();
            }
        }
        return raw;
    }

    static void applyImportedPayload(ConfigPayload payload, Set enabledModules, boolean includeKeybinds) {
        Map<String, ConfigManager> managerLookup = buildManagerLookup();
        Set<ConfigManager> touchedManagers = new LinkedHashSet<>();
        int[] counts = new int[2]; // [0] = applied, [1] = skipped

        for (Object modObj : payload.getM().entrySet()) {
            Map.Entry modEntry = (Map.Entry) modObj;
            String moduleName = (String) modEntry.getKey();
            if (!enabledModules.contains(moduleName)) {
                continue;
            }
            Map categoriesMap = (Map) modEntry.getValue();
            ConfigManager manager = managerLookup.get(moduleName);
            if (manager == null) {
                counts[1] += countTotalSettingsInModule(categoriesMap);
            } else {
                applyModuleCategories(moduleName, manager, categoriesMap, includeKeybinds, touchedManagers, counts);
            }
        }

        int failedSaves = saveTouchedManagers(touchedManagers);
        reportImportSummary(counts[0], counts[1], failedSaves);
    }

    private static int countTotalSettingsInModule(Map categoriesMap) {
        int total = 0;
        for (Object catValue : categoriesMap.values()) {
            total += ((Map) catValue).size();
        }
        return total;
    }

    private static void applyModuleCategories(
        String moduleName,
        ConfigManager manager,
        Map categoriesMap,
        boolean includeKeybinds,
        Set<ConfigManager> touchedManagers,
        int[] counts
    ) {
        for (Object catObj : categoriesMap.entrySet()) {
            Map.Entry catEntry = (Map.Entry) catObj;
            String categoryName = (String) catEntry.getKey();
            Map settingsMap = (Map) catEntry.getValue();
            SettingCategory category = manager.findCategory(categoryName);
            if (category == null) {
                counts[1] += settingsMap.size();
                continue;
            }
            applyCategorySettings(moduleName, categoryName, manager, category, settingsMap, includeKeybinds, touchedManagers, counts);
        }
    }

    private static void applyCategorySettings(
        String moduleName,
        String categoryName,
        ConfigManager manager,
        SettingCategory category,
        Map settingsMap,
        boolean includeKeybinds,
        Set<ConfigManager> touchedManagers,
        int[] counts
    ) {
        for (Object setObj : settingsMap.entrySet()) {
            Map.Entry setEntry = (Map.Entry) setObj;
            String settingName = (String) setEntry.getKey();
            byte[] bytes = (byte[]) setEntry.getValue();
            Setting setting = category.resolveSetting(settingName);
            if (setting == null || !isShareableSetting(setting, includeKeybinds)) {
                counts[1]++;
                continue;
            }
            try {
                setting.decodeFromBytes(bytes);
                counts[0]++;
                touchedManagers.add(manager);
            } catch (Throwable ex) {
                counts[1]++;
                NebulaClient.INSTANCE.getLOGGER().error(
                    "Config import: failed to apply '" + moduleName + "/" + categoryName + "/" + settingName + "'",
                    ex
                );
            }
        }
    }

    private static int saveTouchedManagers(Set<ConfigManager> touchedManagers) {
        int failures = 0;
        for (ConfigManager manager : touchedManagers) {
            if (!manager.saveConfig()) {
                failures++;
            }
        }
        return failures;
    }

    private static void reportImportSummary(int applied, int skipped, int failedSaves) {
        if (failedSaves > 0) {
            String failedLabel = ConfigSharingUi.valueWithDefaults(failedSaves, "module", null, 4, null);
            NebulaChatLogger.processTextPrimary(
                "Config",
                "Imported config: " + applied + " applied in memory, " + skipped + " skipped. Failed to save "
                    + failedLabel + ". Changes may be lost on restart."
            );
        } else if (applied == 0) {
            NebulaChatLogger.processTextPrimary("Config", "No settings were applied: " + skipped + " skipped");
        } else if (skipped > 0) {
            NebulaChatLogger.processTextPrimary("Config", "Imported config: " + applied + " applied, " + skipped + " skipped");
        } else {
            NebulaChatLogger.processTextAlternate("Config", "Imported config: " + applied + " settings applied");
        }
    }
}
