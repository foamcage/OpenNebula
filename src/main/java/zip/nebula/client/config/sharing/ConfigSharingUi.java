package zip.nebula.client.config.sharing;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

public final class ConfigSharingUi {
    static final boolean isSetting(Setting setting, boolean includeKeybinds) {
        return ConfigSharingCodec.isShareableSetting(setting, includeKeybinds);
    }

    static final List resolveItems() {
        return ConfigSharingCodec.resolveAccessibleManagers();
    }

    static final Map resolveLookupMap() {
        return ConfigSharingCodec.buildManagerLookup();
    }

    static final Map resolveLookupMap(ConfigPayload configPayload, Map managerLookup) {
        return ConfigSharingCodec.buildSettingLookup(configPayload, managerLookup);
    }

    static final void processLookupMap(Map selectionMap, Collection keys) {
        ConfigSharingCodec.toggleAllKeys(selectionMap, keys);
    }

    static final ConfigPayload resolveConfigPayload(ConfigPayload configPayload, Set selectedKeys, boolean includeKeybinds) {
        return ConfigSharingCodec.filterSelectedPayload(configPayload, selectedKeys, includeKeybinds);
    }

    static final String resolveText(int count, String singular, String plural) {
        return count + " " + (count == 1 ? singular : plural);
    }

    public static String valueWithDefaults(int count, String singular, String plural, int mask, Object marker) {
        if ((mask & 4) != 0) {
            plural = singular + "s";
        }
        return resolveText(count, singular, plural);
    }

    private static List<SharingEntry> buildExportEntries(boolean includeKeybinds) {
        List<SharingEntry> builder = CollectionsKt.createListBuilder();
        ConfigManager clientManager = ClientGeneralSettings.INSTANCE.getClient();
        int clientCount = ConfigSharingCodec.countExportableSettings(clientManager, includeKeybinds);
        if (clientCount > 0) {
            builder.add(new SharingEntry("Client", new ModuleData(clientManager, null, clientCount)));
        }

        for (Object item : ModuleRegistry.INSTANCE.getREGISTERED_MODULES()) {
            ModuleBase module = (ModuleBase) item;
            if (!module.isAccessible()) {
                continue;
            }
            int moduleCount = ConfigSharingCodec.countExportableSettings(module.getConfigManager(), includeKeybinds);
            if (moduleCount > 0) {
                builder.add(new SharingEntry(module.getModuleName(), new ModuleData(module.getConfigManager(), module, moduleCount)));
            }
        }
        return CollectionsKt.build(builder);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(Function0 onClose, Composer composer, int idx) {
        composer = composer.startRestartGroup(1414624877);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changedInstance(onClose) ? 4 : 2;
        }

        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Object cachedIncludeKeybinds = composer.rememberedValue();
            if (cachedIncludeKeybinds == Composer.Companion.getEmpty()) {
                cachedIncludeKeybinds = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(cachedIncludeKeybinds);
            }
            MutableState includeKeybindsState = (MutableState) cachedIncludeKeybinds;

            boolean includeKeybinds = isUiState(includeKeybindsState);
            boolean keybindsChanged = composer.changed(includeKeybinds);
            Object cachedEntries = composer.rememberedValue();
            if (keybindsChanged || cachedEntries == Composer.Companion.getEmpty()) {
                cachedEntries = buildExportEntries(includeKeybinds);
                composer.updateRememberedValue(cachedEntries);
            }
            List entries = (List) cachedEntries;

            Object cachedCheckedMap = composer.rememberedValue();
            if (cachedCheckedMap == Composer.Companion.getEmpty()) {
                SnapshotStateMap map = SnapshotStateKt.mutableStateMapOf();
                for (Object item : entries) {
                    SharingEntry entry = (SharingEntry) item;
                    map.put(entry.getKey(), false);
                }
                composer.updateRememberedValue(map);
                cachedCheckedMap = map;
            }
            SnapshotStateMap checkedMap = (SnapshotStateMap) cachedCheckedMap;

            Object cachedSelectedModules = composer.rememberedValue();
            if (cachedSelectedModules == Composer.Companion.getEmpty()) {
                cachedSelectedModules = SnapshotStateKt.derivedStateOf(() -> resolveCount(checkedMap));
                composer.updateRememberedValue(cachedSelectedModules);
            }
            State selectedModulesState = (State) cachedSelectedModules;

            boolean entriesChanged = composer.changed(entries);
            State selectedSettingsState = (State) ComposeStateUtils.remember(
                composer,
                entriesChanged,
                () -> SnapshotStateKt.derivedStateOf(() -> resolveCount(entries, checkedMap))
            );

            int selectedModuleCount = ((Number) selectedModulesState.getValue()).intValue();
            int selectedSettingCount = ((Number) selectedSettingsState.getValue()).intValue();
            String summary = selectedModulesState.getValue()
                + " of "
                + valueWithDefaults(entries.size(), "module", null, 4, null)
                + " \u00b7 "
                + valueWithDefaults(selectedSettingCount, "setting", null, 4, null);
            boolean canExport = selectedModuleCount > 0;

            boolean entriesInstanceChanged = composer.changedInstance(entries);
            Object cachedExportAction = composer.rememberedValue();
            if (entriesInstanceChanged || cachedExportAction == Composer.Companion.getEmpty()) {
                Function0 exportAction = () -> resolveItems(entries, checkedMap, includeKeybindsState);
                composer.updateRememberedValue(exportAction);
                cachedExportAction = exportAction;
            }

            Function2 optionsBlock = ComposableLambdaKt.rememberComposableLambda(
                -666787124,
                true,
                (Function2) (innerComposer, innerFlags) ->
                    renderContent(includeKeybindsState, (Composer) innerComposer, ((Number) innerFlags).intValue()),
                composer,
                54
            );

            Object cachedGroupResolver = composer.rememberedValue();
            if (cachedGroupResolver == Composer.Companion.getEmpty()) {
                Function1 groupResolver = entry -> resolveText((SharingEntry) entry);
                composer.updateRememberedValue(groupResolver);
                cachedGroupResolver = groupResolver;
            }

            ConfigShareDialog.renderPanel(
                "Export Config",
                "Choose which modules to include. The config is copied to your clipboard as a share string.",
                entries,
                checkedMap,
                summary,
                "Export to Clipboard",
                canExport,
                "No modules found",
                (Function0) cachedExportAction,
                onClose,
                false,
                optionsBlock,
                false,
                "upload",
                "clipboard-copy",
                null,
                null,
                "None of your modules have settings that can be shared.",
                (Function1) cachedGroupResolver,
                null,
                null,
                ConfigSharingComposables.INSTANCE.getExportModuleRowLambda(),
                composer,
                12782646 | (1879048192 & (dirty << 27)),
                113273904,
                48,
                1676288
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) ->
                renderContent(onClose, idx, (Composer) recomposer, ((Number) flags).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(ConfigPayload configPayload, Function0 onBack, Function0 onClose, Composer composer, int idx) {
        ConfigSharingUiSections.renderSection(configPayload, onBack, onClose, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(RowScope rowScope, SharingEntry sharingEntry, Composer composer, int idx) {
        ConfigSharingImportRowsUi.renderExportModuleRow(rowScope, sharingEntry, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(boolean checked, boolean isExport, Function1 callback, Composer composer, int idx) {
        ConfigSharingImportRowsUi.renderIncludeKeybindsToggle(checked, isExport, callback, composer, idx);
    }

    static final void exportSelectedSettings(List managers, boolean includeKeybinds) {
        ConfigSharingCodec.exportSelectedSettings(managers, includeKeybinds);
    }

    static final void applyImportedSettings(ConfigPayload configPayload, Set enabledModules, boolean includeKeybinds) {
        processConfigPayload(configPayload, enabledModules, includeKeybinds);
    }

    static final Object decodeConfigSharePayload(String rawInput) {
        return ConfigSharingCodec.decodeConfigSharePayload(rawInput);
    }

    static final boolean isUiState(MutableState state) {
        return (Boolean) state.getValue();
    }

    static final void resetUiState(MutableState state, boolean value) {
        state.setValue(value);
    }

    static final boolean isUiStatePrimary(MutableState state) {
        return (Boolean) state.getValue();
    }

    static final void resetUiStatePrimary(MutableState state, boolean value) {
        state.setValue(value);
    }

    static final Set getItemSet(State state) {
        return (Set) state.getValue();
    }

    public static final int resolveCount(SnapshotStateMap snapshotStateMap) {
        if (snapshotStateMap.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (Object obj : snapshotStateMap.entrySet()) {
            Map.Entry entry = (Map.Entry) obj;
            if ((Boolean) entry.getValue()) {
                count++;
            }
        }
        return count;
    }

    public static final int resolveCount(List entries, SnapshotStateMap checkedMap) {
        int total = 0;
        for (Object item : entries) {
            SharingEntry entry = (SharingEntry) item;
            if (Objects.equals(checkedMap.get(entry.getKey()), true)) {
                total += ((ModuleData) entry.getData()).getSettingCount();
            }
        }
        return total;
    }

    public static final Unit resolveItems(List entries, SnapshotStateMap checkedMap, MutableState includeKeybindsState) {
        List<ConfigManager> selectedManagers = new ArrayList<>();
        for (Object item : entries) {
            SharingEntry entry = (SharingEntry) item;
            if (!Objects.equals(checkedMap.get(entry.getKey()), true)) {
                continue;
            }
            ConfigManager manager = ((ModuleData) entry.getData()).getManager();
            if (manager != null) {
                selectedManagers.add(manager);
            }
        }
        exportSelectedSettings(selectedManagers, isUiState(includeKeybindsState));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, boolean value) {
        resetUiState(state, value);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(MutableState includeKeybindsState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean checked = isUiState(includeKeybindsState);
            Object cachedCb = composer.rememberedValue();
            if (cachedCb == Composer.Companion.getEmpty()) {
                Function1 callback = boolVal -> resolveUiState(includeKeybindsState, (Boolean) boolVal);
                composer.updateRememberedValue(callback);
                cachedCb = callback;
            }
            renderSectionAlt(checked, true, (Function1) cachedCb, composer, 432);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final String resolveText(SharingEntry sharingEntry) {
        return ((ModuleData) sharingEntry.getData()).getClient();
    }

    public static final Unit renderContent(Function0 onClose, int idx, Composer composer, int changed) {
        renderSection(onClose, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Set resolveItemSet(Set enabledKeys, SnapshotStateMap selectionMap) {
        Set<Object> selected = new LinkedHashSet<>();
        for (Object item : enabledKeys) {
            if (Objects.equals(selectionMap.get(item), true)) {
                selected.add(item);
            }
        }
        return selected;
    }

    public static final Unit resolveConfigPayloadAlt(ConfigPayload configPayload, State selectedState, MutableState includeKeybindsState) {
        boolean includeKeybinds = isUiStatePrimary(includeKeybindsState);
        ConfigPayload filtered = resolveConfigPayload(configPayload, getItemSet(selectedState), includeKeybinds);
        applyImportedSettings(filtered, filtered.getM().keySet(), includeKeybinds);
        return Unit.INSTANCE;
    }

    public static final Unit resolveLookupMap(
        Map settingLookup,
        MutableState includeKeybindsState,
        SnapshotStateMap selectionMap,
        boolean includeKeybinds
    ) {
        resetUiStatePrimary(includeKeybindsState, includeKeybinds);
        if (!includeKeybinds) {
            for (Object obj : settingLookup.entrySet()) {
                Map.Entry entry = (Map.Entry) obj;
                if (entry.getValue() instanceof KeybindSetting) {
                    selectionMap.remove(entry.getKey());
                }
            }
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
        Map settingLookup,
        SnapshotStateMap selectionMap,
        MutableState includeKeybindsState,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean checked = isUiStatePrimary(includeKeybindsState);
            boolean depsChanged = composer.changedInstance(settingLookup) | composer.changed(selectionMap);
            Object cachedCb = composer.rememberedValue();
            if (depsChanged || cachedCb == Composer.Companion.getEmpty()) {
                Function1 callback = boolVal -> resolveLookupMap(settingLookup, includeKeybindsState, selectionMap, (Boolean) boolVal);
                composer.updateRememberedValue(callback);
                cachedCb = callback;
            }
            renderSectionAlt(checked, false, (Function1) cachedCb, composer, 48);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(Function0 onBack, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            NebulaUiPrimitives.renderSection("Back", onBack, null, null, ButtonStyleVariant.Ghost, false, composer, 24582, 44);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveObservableMap(SnapshotStateMap selectionMap, Set keys) {
        processLookupMap(selectionMap, keys);
        return Unit.INSTANCE;
    }

    public static final Unit getObservableMap(SnapshotStateMap expandedMap, SharingEntry entry) {
        expandedMap.put(entry.getKey(), !Objects.equals(expandedMap.get(entry.getKey()), true));
        return Unit.INSTANCE;
    }

    public static final Unit resolveObservableMap(SnapshotStateMap selectionMap, List keys, boolean ignored) {
        processLookupMap(selectionMap, keys);
        return Unit.INSTANCE;
    }

    public static final Unit getObservableMapAlt(SnapshotStateMap selectionMap, ImportSettingKey key) {
        selectionMap.put(key, !Objects.equals(selectionMap.get(key), true));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
        Set duplicateNames,
        ImportSettingKey settingKey,
        Set enabledKeys,
        RowScope rowScope,
        SharingEntry sharingEntry,
        boolean checked,
        Composer composer,
        int idx
    ) {
        return ConfigSharingImportRowsUi.renderImportSettingRowContent(
            duplicateNames, settingKey, enabledKeys, rowScope, sharingEntry, checked, composer, idx
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(
        List entries,
        Map keysByModule,
        SnapshotStateMap expandedMap,
        Set enabledKeys,
        SnapshotStateMap selectionMap,
        State selectedSetState,
        ColumnScope columnScope,
        Composer composer,
        int idx
    ) {
        return ConfigSharingImportRowsUi.renderImportModulesList(
            entries, keysByModule, expandedMap, enabledKeys, selectionMap, selectedSetState, columnScope, composer, idx
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(
        Set enabledKeys,
        SnapshotStateMap selectionMap,
        State selectedSetState,
        List entries,
        Map keysByModule,
        SnapshotStateMap expandedMap,
        Composer composer,
        int idx
    ) {
        return ConfigSharingImportRowsUi.renderImportModulesSection(
            enabledKeys, selectionMap, selectedSetState, entries, keysByModule, expandedMap, composer, idx
        );
    }

    public static final Unit renderContent(ConfigPayload payload, Function0 onBack, Function0 onClose, int idx, Composer composer, int changed) {
        renderSection(payload, onBack, onClose, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(RowScope rowScope, SharingEntry entry, int idx, Composer composer, int changed) {
        renderSection(rowScope, entry, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(boolean checked, boolean isExport, Function1 callback, int idx, Composer composer, int changed) {
        renderSectionAlt(checked, isExport, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void processConfigPayload(ConfigPayload configPayload, Set enabledModules, boolean includeKeybinds) {
        ConfigSharingCodec.applyImportedPayload(configPayload, enabledModules, includeKeybinds);
    }

    public static final void renderSectionPrimary(ConfigPayload configPayload, Function0 onBack, Function0 onClose, Composer composer, int idx) {
        renderSection(configPayload, onBack, onClose, composer, idx);
    }

    public static final Object resolveTextAlt(String rawInput) {
        return decodeConfigSharePayload(rawInput);
    }

    public static final void renderSectionPrimary(Function0 onClose, Composer composer, int idx) {
        renderSection(onClose, composer, idx);
    }

    public static final void renderSectionPrimary(RowScope rowScope, SharingEntry sharingEntry, Composer composer, int idx) {
        renderSection(rowScope, sharingEntry, composer, idx);
    }

    public static final class Holder implements Grouping {
        public final Iterable iterable;

        public Holder(Iterable iterable) {
            this.iterable = iterable;
        }

        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            return ((ImportSettingKey) obj).getName();
        }
    }

    public static final class ImportSettingKey {
        public final String module;
        public final String category;
        public final String name;

        public ImportSettingKey(String module, String category, String name) {
            this.module = module;
            this.category = category;
            this.name = name;
        }

        public final String getModule() {
            return this.module;
        }

        public final String getCategory() {
            return this.category;
        }

        public final String getName() {
            return this.name;
        }

        @Override
        public String toString() {
            return "ImportSettingKey(module=" + this.module + ", category=" + this.category + ", name=" + this.name + ")";
        }

        @Override
        public int hashCode() {
            int result = this.module.hashCode();
            result = result * 31 + this.category.hashCode();
            return result * 31 + this.name.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ImportSettingKey that)) {
                return false;
            }
            return Objects.equals(this.module, that.module)
                && Objects.equals(this.category, that.category)
                && Objects.equals(this.name, that.name);
        }
    }

    public static final class ModuleData {
        public final ConfigManager manager;
        public final ModuleBase module;
        public final int settingCount;

        public ModuleData(ConfigManager manager, ModuleBase module, int settingCount) {
            this.manager = manager;
            this.module = module;
            this.settingCount = settingCount;
        }

        public final ConfigManager getManager() {
            return this.manager;
        }

        public final ModuleBase getModule() {
            return this.module;
        }

        public final int getSettingCount() {
            return this.settingCount;
        }

        public final String getClient() {
            if (this.module != null) {
                return this.module.getCategoryName();
            }
            return this.manager != null ? "Client" : "Unknown modules";
        }

        @Override
        public String toString() {
            return "ModuleData(manager=" + this.manager + ", module=" + this.module + ", settingCount=" + this.settingCount + ")";
        }

        @Override
        public int hashCode() {
            int result = this.manager == null ? 0 : this.manager.hashCode();
            result = result * 31 + (this.module == null ? 0 : this.module.hashCode());
            return result * 31 + Integer.hashCode(this.settingCount);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof ModuleData that)) {
                return false;
            }
            return Objects.equals(this.manager, that.manager)
                && Objects.equals(this.module, that.module)
                && this.settingCount == that.settingCount;
        }
    }
}
