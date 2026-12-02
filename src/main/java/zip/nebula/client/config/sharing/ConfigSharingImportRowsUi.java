package zip.nebula.client.config.sharing;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.GroupingKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import zip.nebula.client.config.sharing.ConfigSharingUi.Holder;
import zip.nebula.client.config.sharing.ConfigSharingUi.ImportSettingKey;
import zip.nebula.client.config.sharing.ConfigSharingUi.ModuleData;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class ConfigSharingImportRowsUi {
    private ConfigSharingImportRowsUi() {
    }

    private static String resolveEntrySubtitle(SharingEntry sharingEntry) {
        ModuleData data = (ModuleData) sharingEntry.getData();
        if (data.getManager() == null && data.getModule() == null) {
            return "Not in your client, will be skipped";
        }
        ModuleBase module = data.getModule();
        if (module != null && !module.isAccessible()) {
            return "Unavailable for your role, will be skipped";
        }
        if (!sharingEntry.isEnabled()) {
            return "No compatible settings with the current options";
        }
        return module == null ? "Client-wide settings" : module.getDescription();
    }

    private static int sharingEntryDirtyBits(Composer composer, SharingEntry entry, int changed) {
        boolean entryChanged = (changed & 64) == 0 ? composer.changed(entry) : composer.changedInstance(entry);
        return entryChanged ? 32 : 16;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderExportModuleRow(RowScope rowScope, SharingEntry sharingEntry, Composer composer, int idx) {
        composer = composer.startRestartGroup(-1168295288);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(rowScope) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= sharingEntryDirtyBits(composer, sharingEntry, idx);
        }

        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            float alpha = sharingEntry.isEnabled() ? 1.0F : 0.5F;
            String subtitle = resolveEntrySubtitle(sharingEntry);
            Modifier columnModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy policy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, policy, columnModifier);

            TextStyle titleStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long titleColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer, 6), alpha);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                sharingEntry.getKey(),
                null,
                titleColor,
                null,
                TextUnitKt.getSp(13),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(17),
                ComposeGraphics.textOverflowEllipsis(),
                false,
                1,
                0,
                null,
                titleStyle,
                composer,
                24576,
                25008,
                108522
            );

            if (!subtitle.isEmpty()) {
                composer.startReplaceGroup(-1482025783);
                TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                long subtitleColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F * alpha);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    subtitle,
                    null,
                    subtitleColor,
                    null,
                    TextUnitKt.getSp(12),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    TextUnitKt.getSp(15),
                    ComposeGraphics.textOverflowEllipsis(),
                    false,
                    1,
                    0,
                    null,
                    bodyStyle,
                    composer,
                    24576,
                    25008,
                    108522
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1481701616);
                composer.endReplaceGroup();
            }
            composer.endNode();

            ModuleData data = (ModuleData) sharingEntry.getData();
            String countLabel = ConfigSharingUi.valueWithDefaults(data.getSettingCount(), "setting", null, 4, null);
            TextStyle countStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long countColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F * alpha);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                countLabel,
                null,
                countColor,
                null,
                TextUnitKt.getSp(12),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(15),
                0,
                false,
                0,
                0,
                null,
                countStyle,
                composer,
                24576,
                48,
                129002
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) ->
                ConfigSharingUi.renderContentAlt(rowScope, sharingEntry, idx, (Composer) recomposer, ((Number) flags).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderIncludeKeybindsToggle(boolean checked, boolean isExport, Function1 callback, Composer composer, int idx) {
        composer = composer.startRestartGroup(1149349073);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(checked) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(isExport) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changedInstance(callback) ? 256 : 128;
        }

        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            String description = isExport
                ? "Also share your keybind settings"
                : "Also apply the keybinds stored in this config";
            ConfigShareDialog.renderPanel(
                "Include keybinds",
                description,
                checked,
                callback,
                composer,
                6 | (896 & (dirty << 6)) | (7168 & (dirty << 3))
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (recomposer, flags) ->
                ConfigSharingUi.renderContentAlt(checked, isExport, callback, idx, (Composer) recomposer, ((Number) flags).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit renderImportSettingRowContent(
        Set duplicateNames,
        ImportSettingKey settingKey,
        Set enabledKeys,
        RowScope rowScope,
        SharingEntry sharingEntry,
        boolean checked,
        Composer composer,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(rowScope) ? 4 : 2;
        }

        if (composer.shouldExecute((dirty & 1027) != 1026, dirty & 1)) {
            String label = duplicateNames.contains(settingKey.getName())
                ? settingKey.getCategory() + " / " + settingKey.getName()
                : settingKey.getName();
            Modifier weighted = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Modifier padded = ComposeLayout.paddingLTRB(weighted, ComposeUnits.dp(28.0F), 0.0F, 0.0F, 0.0F, 14);
            float alpha = enabledKeys.contains(settingKey) ? 1.0F : 0.5F;
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer, 6), alpha);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label,
                padded,
                color,
                null,
                TextUnitKt.getSp(13),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(17),
                ComposeGraphics.textOverflowEllipsis(),
                false,
                1,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                24576,
                25008,
                108520
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static List<ImportSettingKey> filterEnabledModuleKeys(List moduleKeys, Set enabledKeys) {
        List<ImportSettingKey> result = new ArrayList<>();
        for (Object item : moduleKeys) {
            ImportSettingKey key = (ImportSettingKey) item;
            if (enabledKeys.contains(key)) {
                result.add(key);
            }
        }
        return result;
    }

    private static int countCheckedKeys(List<ImportSettingKey> keys, SnapshotStateMap selectionMap) {
        int checkedCount = 0;
        for (ImportSettingKey key : keys) {
            if (Objects.equals(selectionMap.get(key), true)) {
                checkedCount++;
            }
        }
        return checkedCount;
    }

    private static Set<String> computeDuplicateSettingNames(List moduleKeys) {
        Map counts = GroupingKt.eachCount(new Holder(moduleKeys));
        Map<String, Integer> duplicates = new LinkedHashMap<>();
        for (Object obj : counts.entrySet()) {
            Map.Entry entry = (Map.Entry) obj;
            int count = ((Number) entry.getValue()).intValue();
            if (count > 1) {
                duplicates.put((String) entry.getKey(), count);
            }
        }
        return duplicates.keySet();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit renderImportModulesList(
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
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            int rowIndex = 0;
            for (Object item : entries) {
                int currentIndex = rowIndex++;
                if (currentIndex < 0) {
                    CollectionsKt.throwIndexOverflow();
                }

                SharingEntry moduleEntry = (SharingEntry) item;
                composer.startMovableGroup(-1108243637, moduleEntry.getKey());
                if (currentIndex > 0) {
                    composer.startReplaceGroup(-1108246908);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(4131311);
                    composer.endReplaceGroup();
                }

                Object rawKeys = keysByModule.get(moduleEntry.getKey());
                List moduleKeys = rawKeys != null ? (List) rawKeys : CollectionsKt.emptyList();
                List<ImportSettingKey> activeKeys = filterEnabledModuleKeys(moduleKeys, enabledKeys);
                int checkedCount = countCheckedKeys(activeKeys, selectionMap);

                boolean keysChanged = composer.changed(moduleKeys);
                Object cachedDupes = composer.rememberedValue();
                if (keysChanged || cachedDupes == Composer.Companion.getEmpty()) {
                    cachedDupes = computeDuplicateSettingNames(moduleKeys);
                    composer.updateRememberedValue(cachedDupes);
                }
                Set duplicateNames = (Set) cachedDupes;

                Modifier headerRowMod = ComposeLayout.paddingHV(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(16.0F),
                    ComposeUnits.dp(4.0F)
                );
                Arrangement.HorizontalOrVertical spaced12 = ComposeLayout.spacedBy(ComposeUnits.dp(12.0F));
                MeasurePolicy headerPolicy = RowKt.rowMeasurePolicy(
                    spaced12,
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, headerPolicy, headerRowMod);

                Modifier expandClickBase = ComposeLayout.rowWeight(RowScopeInstance.INSTANCE, Modifier.Companion, 1.0F, false, 2);
                boolean hasModuleKeys = !moduleKeys.isEmpty();
                boolean expandDepsChanged = composer.changed(expandedMap) | composer.changedInstance(moduleEntry);
                Object cachedToggleExpand = composer.rememberedValue();
                if (expandDepsChanged || cachedToggleExpand == Composer.Companion.getEmpty()) {
                    Function0 toggleExpand = () -> ConfigSharingUi.getObservableMap(expandedMap, moduleEntry);
                    composer.updateRememberedValue(toggleExpand);
                    cachedToggleExpand = toggleExpand;
                }

                PointerIcon hoverIcon = hasModuleKeys ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault();
                Modifier clickableHeader = ComposeInteraction.pointerHoverIcon(
                    ComposeUiReflectBridge.ClickableKt_clickable_oSLSa3U$default(
                        expandClickBase, hasModuleKeys, null, null, null, (Function0) cachedToggleExpand, 14, null
                    ),
                    hoverIcon,
                    false,
                    2
                );
                Modifier innerHeaderMod = ComposeLayout.paddingHVDefault(clickableHeader, 0.0F, ComposeUnits.dp(7.0F), 1);
                Arrangement.HorizontalOrVertical spaced8 = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
                MeasurePolicy innerHeaderPolicy = RowKt.rowMeasurePolicy(
                    spaced8,
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, innerHeaderPolicy, innerHeaderMod);

                boolean isExpanded = Objects.equals(expandedMap.get(moduleEntry.getKey()), true);
                Painter chevron = ComposeImageResources.rememberIconPainter(
                    isExpanded ? "chevron-down" : "chevron-right",
                    composer,
                    0
                );
                String chevronDesc = (isExpanded ? "Collapse " : "Expand ") + moduleEntry.getKey();
                float headerAlpha = hasModuleKeys ? 1.0F : 0.5F;
                long iconColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), headerAlpha);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    chevron,
                    chevronDesc,
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)),
                    iconColor,
                    composer,
                    384 | Painter.$stable,
                    0
                );
                long titleColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onBackground(composer, 6), headerAlpha);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    moduleEntry.getKey(),
                    null,
                    titleColor,
                    null,
                    TextUnitKt.getSp(13),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    TextUnitKt.getSp(17),
                    ComposeGraphics.textOverflowEllipsis(),
                    false,
                    1,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer,
                    24576,
                    25008,
                    108522
                );
                composer.endNode();

                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    checkedCount + " / " + activeKeys.size(),
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null,
                    TextUnitKt.getSp(12),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576,
                    0,
                    131050
                );

                boolean allModuleChecked = !activeKeys.isEmpty() && checkedCount == activeKeys.size();
                boolean indeterminate = checkedCount >= 1 && checkedCount < activeKeys.size();
                boolean canToggleModule = !activeKeys.isEmpty();
                boolean checkDepsChanged = composer.changed(selectionMap) | composer.changedInstance(activeKeys);
                Object cachedCheckCb = composer.rememberedValue();
                if (checkDepsChanged || cachedCheckCb == Composer.Companion.getEmpty()) {
                    Function1 callback = boolVal -> ConfigSharingUi.resolveObservableMap(selectionMap, activeKeys, (Boolean) boolVal);
                    composer.updateRememberedValue(callback);
                    cachedCheckCb = callback;
                }

                NebulaUiPrimitives.renderSection(allModuleChecked, (Function1) cachedCheckCb, null, canToggleModule, indeterminate, composer, 0, 4);
                composer.endNode();

                if (!isExpanded) {
                    composer.startReplaceGroup(9195471);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(7666520);
                    for (Object keyItem : moduleKeys) {
                        ImportSettingKey settingKey = (ImportSettingKey) keyItem;
                        composer.startMovableGroup(-426503794, settingKey);
                        NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(44.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                        SharingEntry settingEntry = new SharingEntry(settingKey.getName(), settingKey, enabledKeys.contains(settingKey));
                        boolean settingChecked = ConfigSharingUi.getItemSet(selectedSetState).contains(settingKey);
                        boolean rowDepsChanged = composer.changed(selectionMap) | composer.changed(settingKey);
                        Object cachedRowClick = composer.rememberedValue();
                        if (rowDepsChanged || cachedRowClick == Composer.Companion.getEmpty()) {
                            Function0 toggleSetting = () -> ConfigSharingUi.getObservableMapAlt(selectionMap, settingKey);
                            composer.updateRememberedValue(toggleSetting);
                            cachedRowClick = toggleSetting;
                        }

                        ConfigShareDialog.renderPanelEntry(
                            settingEntry,
                            settingChecked,
                            (Function0) cachedRowClick,
                            ComposableLambdaKt.rememberComposableLambda(
                                -2042479888,
                                true,
                                (Function5) (rowScope, entry, checkedFlag, innerComposer, innerFlags) ->
                                    ConfigSharingUi.renderContent(
                                        duplicateNames,
                                        settingKey,
                                        enabledKeys,
                                        (RowScope) rowScope,
                                        (SharingEntry) entry,
                                        (Boolean) checkedFlag,
                                        (Composer) innerComposer,
                                        ((Number) innerFlags).intValue()
                                    ),
                                composer,
                                54
                            ),
                            composer,
                            3072 | SharingEntry.STABLE_MASK
                        );
                        composer.endMovableGroup();
                    }
                    composer.endReplaceGroup();
                }

                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static Unit renderImportModulesSection(
        Set enabledKeys,
        SnapshotStateMap selectionMap,
        State selectedSetState,
        List entries,
        Map keysByModule,
        SnapshotStateMap expandedMap,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(vertical, Alignment.Companion.getStart(), composer, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, Modifier.Companion);

            Modifier rowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getCenterVertically(),
                composer,
                48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);

            Modifier labelMod = ComposeLayout.paddingLTRB(
                ComposeLayout.rowWeight(RowScopeInstance.INSTANCE, Modifier.Companion, 1.0F, false, 2),
                ComposeUnits.dp(4.0F),
                0.0F,
                0.0F,
                0.0F,
                14
            );
            NebulaUiPrimitives.renderSection("Modules", labelMod, composer, 6, 0);

            int selectedCount = ConfigSharingUi.getItemSet(selectedSetState).size();
            int totalEnabled = enabledKeys.size();
            boolean allSelected = !enabledKeys.isEmpty() && selectedCount == totalEnabled;
            boolean partiallySelected = selectedCount >= 1 && selectedCount < totalEnabled;
            boolean hasAnyEnabled = !enabledKeys.isEmpty();
            boolean toggleDeps = composer.changed(selectionMap) | composer.changedInstance(enabledKeys);
            Object toggleAllCb = ComposeStateUtils.remember(
                composer,
                toggleDeps,
                () -> (Function0) (() -> ConfigSharingUi.resolveObservableMap(selectionMap, enabledKeys))
            );

            ConfigShareDialog.renderPanelExtra(allSelected, partiallySelected, hasAnyEnabled, (Function0) toggleAllCb, composer, 0);
            composer.endNode();

            NebulaUiPrimitives.renderSectionExtra(
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -579881998,
                    true,
                    (Function3) (columnScope, innerComposer, innerFlags) ->
                        ConfigSharingUi.renderContent(
                            entries,
                            keysByModule,
                            expandedMap,
                            enabledKeys,
                            selectionMap,
                            selectedSetState,
                            (ColumnScope) columnScope,
                            (Composer) innerComposer,
                            ((Number) innerFlags).intValue()
                        ),
                    composer,
                    54
                ),
                composer,
                48,
                1
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
