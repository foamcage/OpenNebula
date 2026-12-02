package zip.nebula.client.config.sharing;

import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.sharing.ConfigSharingUi.ImportSettingKey;
import zip.nebula.client.config.sharing.ConfigSharingUi.ModuleData;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

/** Extracted helper routines for {@link ConfigSharingUi}. */
final class ConfigSharingUiSections {
    private ConfigSharingUiSections() {
    }

    private static int computePayloadDirtyFlag(Composer composer, ConfigPayload payload, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(payload) : composer.changedInstance(payload);
        return changed ? 4 : 2;
    }

    private static Map<String, List<ImportSettingKey>> groupKeysByModule(Map settingLookup) {
        Map<String, List<ImportSettingKey>> grouped = new LinkedHashMap<>();
        for (Object item : settingLookup.keySet()) {
            ImportSettingKey key = (ImportSettingKey) item;
            grouped.computeIfAbsent(key.getModule(), ignored -> new ArrayList<>()).add(key);
        }
        return grouped;
    }

    private static Set<ImportSettingKey> filterEnabledSettingKeys(Map settingLookup, boolean includeKeybinds) {
        Map<ImportSettingKey, Setting> filtered = new LinkedHashMap<>();
        for (Object obj : settingLookup.entrySet()) {
            Map.Entry entry = (Map.Entry) obj;
            Setting setting = (Setting) entry.getValue();
            if (ConfigSharingUi.isSetting(setting, includeKeybinds)) {
                filtered.put((ImportSettingKey) entry.getKey(), setting);
            }
        }
        return filtered.keySet();
    }

    private static List<SharingEntry> buildImportEntries(ConfigPayload payload, Map managerLookup, Set enabledKeys) {
        Set moduleNames = payload.getM().keySet();
        List<SharingEntry> entries = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(moduleNames, 10));
        for (Object item : moduleNames) {
            String moduleName = (String) item;
            ConfigManager manager = (ConfigManager) managerLookup.get(moduleName);
            ModuleBase module = findRegisteredModuleByConfigName(moduleName);
            int enabledCount = countEnabledKeysForModule(enabledKeys, moduleName);
            entries.add(new SharingEntry(
                moduleName,
                new ModuleData(manager, module, enabledCount),
                manager != null && enabledCount > 0
            ));
        }
        return CollectionsKt.sortedWith(
            entries,
            (Comparator<SharingEntry>) (a, b) -> ComparisonsKt.compareValues(!a.isEnabled(), !b.isEnabled())
        );
    }

    private static ModuleBase findRegisteredModuleByConfigName(String configName) {
        for (Object item : ModuleRegistry.INSTANCE.getREGISTERED_MODULES()) {
            ModuleBase module = (ModuleBase) item;
            if (Objects.equals(module.getConfigManager().getConfigName(), configName)) {
                return module;
            }
        }
        return null;
    }

    private static int countEnabledKeysForModule(Set enabledKeys, String moduleName) {
        int count = 0;
        for (Object item : enabledKeys) {
            ImportSettingKey key = (ImportSettingKey) item;
            if (Objects.equals(key.getModule(), moduleName)) {
                count++;
            }
        }
        return count;
    }

    private static int countUnrecognizedSettings(ConfigPayload payload, Map managerLookup) {
        int totalUnrecognized = 0;
        for (Object modObj : payload.getM().entrySet()) {
            Map.Entry modEntry = (Map.Entry) modObj;
            ConfigManager manager = (ConfigManager) managerLookup.get(modEntry.getKey());
            if (manager == null) {
                continue;
            }
            totalUnrecognized += countMissingInManager(manager, (Map) modEntry.getValue());
        }
        return totalUnrecognized;
    }

    private static int countMissingInManager(ConfigManager manager, Map categoriesMap) {
        int missing = 0;
        for (Object catObj : categoriesMap.entrySet()) {
            Map.Entry catEntry = (Map.Entry) catObj;
            SettingCategory category = manager.findCategory((String) catEntry.getKey());
            Map settingsMap = (Map) catEntry.getValue();
            if (category == null) {
                missing += settingsMap.size();
                continue;
            }
            for (Object settingNameObj : settingsMap.keySet()) {
                if (category.resolveSetting((String) settingNameObj) == null) {
                    missing++;
                }
            }
        }
        return missing;
    }

    private static boolean hasUnavailableModules(List entries) {
        for (Object item : entries) {
            if (!((SharingEntry) item).isEnabled()) {
                return true;
            }
        }
        return false;
    }

    private static String buildSelectionSummary(Set selectedKeys, Collection enabledKeys) {
        List<String> selectedModules = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(selectedKeys, 10));
        for (Object item : selectedKeys) {
            selectedModules.add(((ImportSettingKey) item).getModule());
        }
        return ConfigSharingUi.valueWithDefaults(CollectionsKt.distinct(selectedModules).size(), "module", null, 4, null)
            + " \u00b7 "
            + selectedKeys.size()
            + " of "
            + ConfigSharingUi.valueWithDefaults(enabledKeys.size(), "setting", null, 4, null);
    }

    private static String buildImportNotice(List entries, int unrecognizedCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("Applying overwrites only checked settings. Unchecked settings stay unchanged.");
        if (hasUnavailableModules(entries)) {
            sb.append(" Unavailable modules are disabled and will be skipped.");
        }
        if (unrecognizedCount > 0) {
            sb.append(" ")
                .append(ConfigSharingUi.valueWithDefaults(unrecognizedCount, "unrecognized setting", null, 4, null))
                .append(" will be skipped.");
        }
        sb.append(" Incompatible values will be skipped.");
        return sb.toString();
    }

    static void renderSection(ConfigPayload configPayload, Function0 onBack, Function0 onClose, Composer composer, int idx) {
        composer = composer.startRestartGroup(-1676094350);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= computePayloadDirtyFlag(composer, configPayload, idx);
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changedInstance(onBack) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changedInstance(onClose) ? 256 : 128;
        }

        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Object cachedIncludeKb = composer.rememberedValue();
            if (cachedIncludeKb == Composer.Companion.getEmpty()) {
                cachedIncludeKb = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(cachedIncludeKb);
            }
            MutableState includeKeybindsState = (MutableState) cachedIncludeKb;

            Map managerLookup = (Map) ComposeStateUtils.remember(composer, ConfigSharingUi::resolveLookupMap);
            boolean payloadChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changed(configPayload));

            Object cachedSettingLookup = composer.rememberedValue();
            if (payloadChanged || cachedSettingLookup == Composer.Companion.getEmpty()) {
                cachedSettingLookup = ConfigSharingUi.resolveLookupMap(configPayload, managerLookup);
                composer.updateRememberedValue(cachedSettingLookup);
            }
            Map settingLookup = (Map) cachedSettingLookup;

            boolean lookupChanged = composer.changed(settingLookup);
            Object cachedKeysByModule = composer.rememberedValue();
            if (lookupChanged || cachedKeysByModule == Composer.Companion.getEmpty()) {
                cachedKeysByModule = groupKeysByModule(settingLookup);
                composer.updateRememberedValue(cachedKeysByModule);
            }
            Map keysByModule = (Map) cachedKeysByModule;

            boolean includeKeybinds = ConfigSharingUi.isUiStatePrimary(includeKeybindsState);
            boolean enabledDepsChanged = composer.changed(settingLookup) | composer.changed(includeKeybinds);
            Object cachedEnabledKeys = composer.rememberedValue();
            if (enabledDepsChanged || cachedEnabledKeys == Composer.Companion.getEmpty()) {
                cachedEnabledKeys = filterEnabledSettingKeys(settingLookup, includeKeybinds);
                composer.updateRememberedValue(cachedEnabledKeys);
            }
            Set enabledKeys = (Set) cachedEnabledKeys;

            Object cachedSelectionMap = composer.rememberedValue();
            if (payloadChanged || cachedSelectionMap == Composer.Companion.getEmpty()) {
                cachedSelectionMap = SnapshotStateKt.mutableStateMapOf();
                composer.updateRememberedValue(cachedSelectionMap);
            }
            SnapshotStateMap selectionMap = (SnapshotStateMap) cachedSelectionMap;

            Object cachedExpandedMap = composer.rememberedValue();
            if (payloadChanged || cachedExpandedMap == Composer.Companion.getEmpty()) {
                cachedExpandedMap = SnapshotStateKt.mutableStateMapOf();
                composer.updateRememberedValue(cachedExpandedMap);
            }
            SnapshotStateMap expandedMap = (SnapshotStateMap) cachedExpandedMap;

            boolean enabledChanged = composer.changed(enabledKeys);
            Object cachedSelectedSetState = composer.rememberedValue();
            if (enabledChanged || cachedSelectedSetState == Composer.Companion.getEmpty()) {
                cachedSelectedSetState = SnapshotStateKt.derivedStateOf(
                    () -> ConfigSharingUi.resolveItemSet(enabledKeys, selectionMap)
                );
                composer.updateRememberedValue(cachedSelectedSetState);
            }
            State selectedSetState = (State) cachedSelectedSetState;

            boolean entriesDeps = payloadChanged | composer.changed(enabledKeys);
            Object cachedEntries = composer.rememberedValue();
            if (entriesDeps || cachedEntries == Composer.Companion.getEmpty()) {
                cachedEntries = buildImportEntries(configPayload, managerLookup, enabledKeys);
                composer.updateRememberedValue(cachedEntries);
            }
            List entries = (List) cachedEntries;

            Object cachedUnrecognized = composer.rememberedValue();
            if (payloadChanged || cachedUnrecognized == Composer.Companion.getEmpty()) {
                cachedUnrecognized = countUnrecognizedSettings(configPayload, managerLookup);
                composer.updateRememberedValue(cachedUnrecognized);
            }
            int unrecognizedCount = ((Number) cachedUnrecognized).intValue();

            Set selectedKeys = ConfigSharingUi.getItemSet(selectedSetState);
            String summary = buildSelectionSummary(selectedKeys, enabledKeys);
            boolean canApply = !selectedKeys.isEmpty();
            String notice = buildImportNotice(entries, unrecognizedCount);

            boolean applyDeps = ((dirty & 14) == 4 || ((dirty & 8) != 0 && composer.changedInstance(configPayload)))
                | composer.changed(selectedSetState);
            Object cachedApplyAction = composer.rememberedValue();
            if (applyDeps || cachedApplyAction == Composer.Companion.getEmpty()) {
                Function0 applyAction = () -> ConfigSharingUi.resolveConfigPayloadAlt(configPayload, selectedSetState, includeKeybindsState);
                composer.updateRememberedValue(applyAction);
                cachedApplyAction = applyAction;
            }

            ConfigShareDialog.renderPanel(
                "Import Config",
                "Expand modules to choose individual settings, or use their checkboxes to select all.",
                entries,
                null,
                summary,
                "Apply Config",
                canApply,
                "No modules found",
                (Function0) cachedApplyAction,
                onClose,
                false,
                ComposableLambdaKt.rememberComposableLambda(
                    -1422814255,
                    true,
                    (Function2) (innerComposer, innerFlags) ->
                        ConfigSharingUi.renderContent(
                            settingLookup,
                            selectionMap,
                            includeKeybindsState,
                            (Composer) innerComposer,
                            ((Number) innerFlags).intValue()
                        ),
                    composer,
                    54
                ),
                false,
                "download",
                "download",
                notice,
                null,
                "This config doesn't contain any settings.",
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -633881295,
                    true,
                    (Function3) (rowScope, innerComposer, innerFlags) ->
                        ConfigSharingUi.renderContentAlt(
                            onBack,
                            (RowScope) rowScope,
                            (Composer) innerComposer,
                            ((Number) innerFlags).intValue()
                        ),
                    composer,
                    54
                ),
                ComposableLambdaKt.rememberComposableLambda(
                    532444911,
                    true,
                    (Function2) (innerComposer, innerFlags) ->
                        ConfigSharingUi.renderContentAlt(
                            enabledKeys,
                            selectionMap,
                            selectedSetState,
                            entries,
                            keysByModule,
                            expandedMap,
                            (Composer) innerComposer,
                            KotlinReflectBridge.unboxInt(innerFlags)
                        ),
                    composer,
                    54
                ),
                null,
                composer,
                12779574 | (1879048192 & (dirty << 21)),
                817917360,
                6,
                2425864
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) ->
                ConfigSharingUi.renderContent(
                    configPayload,
                    onBack,
                    onClose,
                    idx,
                    (Composer) recomposer,
                    ((Number) flags).intValue()
                )
            );
        }
    }
}
