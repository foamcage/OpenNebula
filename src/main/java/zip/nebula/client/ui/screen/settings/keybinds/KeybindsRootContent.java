package zip.nebula.client.ui.screen.settings.keybinds;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindConflictSummary;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.screen.core.KeyboardLayoutVisualizer;
import zip.nebula.client.ui.screen.core.LocalNavController;
import zip.nebula.client.ui.screen.settings.KeybindEditorState;
import zip.nebula.client.ui.screen.settings.KeybindsManagerScreen;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.KeyboardInteractionState;
import zip.nebula.client.ui.widget.input.KeyboardLayoutBuilder;
import zip.nebula.client.ui.widget.input.KeyboardLayoutStandard;
import zip.nebula.client.ui.widget.input.VirtualKeyCap;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

public final class KeybindsRootContent {

    private KeybindsRootContent() {
    }

    private static Map buildConflictSummaries(List visibleEntries) {
        Map byKey = new LinkedHashMap();
        for (Object item : visibleEntries) {
            KeybindEntry entry = (KeybindEntry) item;
            if (entry.getBoundKey().isState()) {
                continue;
            }
            Key key = entry.getBoundKey().getKey();
            List bucket = (List) byKey.get(key);
            if (bucket == null) {
                bucket = new ArrayList();
                byKey.put(key, bucket);
            }
            bucket.add(entry);
        }
        Map result = new LinkedHashMap(MapsKt.mapCapacity(byKey.size()));
        Comparator modComparator = (a, b) -> ComparisonsKt.compareValues(
                ((KeybindEntry) a).getBoundKey().getModifiers(),
                ((KeybindEntry) b).getBoundKey().getModifiers()
        );
        for (Object item : byKey.entrySet()) {
            Map.Entry mapEntry = (Map.Entry) item;
            List sorted = CollectionsKt.sortedWith((List) mapEntry.getValue(), modComparator);
            result.put(mapEntry.getKey(), new KeybindConflictSummary(sorted));
        }
        return result;
    }

    private static HashSet collectLayoutKeys(KeyboardLayoutStandard standard) {
        HashSet keys = new HashSet();
        for (Object item : KeyboardLayoutBuilder.INSTANCE.getKeycapsForLayout(standard)) {
            keys.add(((VirtualKeyCap) item).getKey());
        }
        return keys;
    }

    private static List findExtraBoundKeys(Map conflictSummaries, HashSet layoutKeys) {
        List extras = new ArrayList();
        for (Object item : conflictSummaries.keySet()) {
            Key key = (Key) item;
            if (!layoutKeys.contains(key)) {
                extras.add(key);
            }
        }
        Function1[] comparators = new Function1[] {
            key -> KeybindsManagerScreen.resolveComparable((Key) key),
            key -> KeybindsManagerScreen.getComparable((Key) key)
        };
        return CollectionsKt.sortedWith(extras, ComparisonsKt.compareBy(comparators));
    }

    private static Set filterMatchingKeys(Map conflictSummaries, String trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            return null;
        }
        LinkedHashMap matching = new LinkedHashMap();
        for (Map.Entry entry : (Iterable<Map.Entry>) conflictSummaries.entrySet()) {
            KeybindConflictSummary summary = (KeybindConflictSummary) entry.getValue();
            if (hasMatchingEntry(summary.getEntries(), trimmedQuery)) {
                matching.put(entry.getKey(), summary);
            }
        }
        return matching.keySet();
    }

    private static boolean hasMatchingEntry(List entries, String query) {
        for (Object item : entries) {
            if (((KeybindEntry) item).matchesSearchQuery(query)) {
                return true;
            }
        }
        return false;
    }

    private static KeybindEntry findEntryById(List entries, String targetId) {
        for (Object item : entries) {
            KeybindEntry entry = (KeybindEntry) item;
            if (Objects.equals(entry.getEntryId(), targetId)) {
                return entry;
            }
        }
        return null;
    }

    private static Key resolveActiveEntryBoundKey(KeybindEntry activeEntry) {
        if (activeEntry == null) {
            return null;
        }
        Keybind bound = activeEntry.getBoundKey();
        if (bound == null || bound.getKey() == null || bound.isState()) {
            return null;
        }
        return bound.getKey();
    }

    @Composable
    public static void renderRootScreen(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1800779975);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Object rememberedEditor = composer2.rememberedValue();
            if (rememberedEditor == Composer.Companion.getEmpty()) {
                rememberedEditor = new KeybindEditorState();
                composer2.updateRememberedValue(rememberedEditor);
            }
            KeybindEditorState editorState = (KeybindEditorState) rememberedEditor;

            boolean editorChanged = composer2.changedInstance(editorState);
            Object rememberedDispose = composer2.rememberedValue();
            if (editorChanged || rememberedDispose == Composer.Companion.getEmpty()) {
                rememberedDispose = (Function1) (scope -> KeybindsManagerScreen.createDisposableEffectResult(
                        editorState, (DisposableEffectScope) scope
                ));
                composer2.updateRememberedValue(rememberedDispose);
            }
            EffectsKt.DisposableEffect(editorState, (Function1) rememberedDispose, composer2, 0);

            Object rememberedSearchState = composer2.rememberedValue();
            if (rememberedSearchState == Composer.Companion.getEmpty()) {
                rememberedSearchState = ComposeStateUtils.mutableStateOf("");
                composer2.updateRememberedValue(rememberedSearchState);
            }
            MutableState searchState = (MutableState) rememberedSearchState;
            String trimmedQuery = StringsKt.trim((String) searchState.getValue()).toString();

            NavController navController =
                    (NavController) composer2.consume(LocalNavController.getCOMPOSITION_LOCAL());
            ModuleNavigationState moduleNavState =
                    (ModuleNavigationState) composer2.consume(ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST());

            int changeVersion = editorState.getChangeVersion();
            List macroEntries = editorState.getMacroEntries();
            boolean entriesChanged = composer2.changed(changeVersion) | composer2.changed(macroEntries);
            Object rememberedVisible = composer2.rememberedValue();
            if (entriesChanged || rememberedVisible == Composer.Companion.getEmpty()) {
                rememberedVisible = editorState.getVisibleEntries();
                composer2.updateRememberedValue(rememberedVisible);
            }
            List visibleEntries = (List) rememberedVisible;

            boolean visibleChanged = composer2.changed(visibleEntries);
            Object rememberedSummaries = composer2.rememberedValue();
            if (visibleChanged || rememberedSummaries == Composer.Companion.getEmpty()) {
                rememberedSummaries = buildConflictSummaries(visibleEntries);
                composer2.updateRememberedValue(rememberedSummaries);
            }
            Map conflictSummaries = (Map) rememberedSummaries;

            DropdownSetting layoutSetting = ClientGeneralSettings.INSTANCE.getNone();
            Object rememberedSelector = composer2.rememberedValue();
            if (rememberedSelector == Composer.Companion.getEmpty()) {
                rememberedSelector = new SelectorSettingState(layoutSetting);
                composer2.updateRememberedValue(rememberedSelector);
            }
            State layoutIdxState = ((SelectorSettingState) rememberedSelector)
                    .observeAsState(composer2, SelectorSettingState.COMPOSE_STABILITY);
            List layoutStandards = KeyboardLayoutStandard.getEntries();
            int selectedLayoutIdx = ((Number) layoutIdxState.getValue()).intValue();
            KeyboardLayoutStandard layoutStandard =
                    (selectedLayoutIdx >= 0 && selectedLayoutIdx < layoutStandards.size())
                            ? (KeyboardLayoutStandard) layoutStandards.get(selectedLayoutIdx)
                            : KeyboardLayoutStandard.ANSI;

            boolean stdChanged = composer2.changed(layoutStandard.ordinal());
            Object rememberedLayoutKeys = composer2.rememberedValue();
            if (stdChanged || rememberedLayoutKeys == Composer.Companion.getEmpty()) {
                rememberedLayoutKeys = collectLayoutKeys(layoutStandard);
                composer2.updateRememberedValue(rememberedLayoutKeys);
            }
            HashSet layoutKeys = (HashSet) rememberedLayoutKeys;

            boolean extrasChanged = composer2.changed(conflictSummaries) | composer2.changed(layoutKeys);
            Object rememberedExtraKeys = composer2.rememberedValue();
            if (extrasChanged || rememberedExtraKeys == Composer.Companion.getEmpty()) {
                rememberedExtraKeys = findExtraBoundKeys(conflictSummaries, layoutKeys);
                composer2.updateRememberedValue(rememberedExtraKeys);
            }
            List extraBoundKeys = (List) rememberedExtraKeys;

            boolean matchSetChanged = composer2.changed(conflictSummaries) | composer2.changed(trimmedQuery);
            Object rememberedMatchSet = composer2.rememberedValue();
            if (matchSetChanged || rememberedMatchSet == Composer.Companion.getEmpty()) {
                rememberedMatchSet = filterMatchingKeys(conflictSummaries, trimmedQuery);
                composer2.updateRememberedValue(rememberedMatchSet);
            }
            Set matchingKeySet = (Set) rememberedMatchSet;

            MutableState selectedKeyState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(null)
            );
            MutableState activeEntryIdState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(null)
            );
            KeybindEntry activeEntry = findEntryById(visibleEntries, (String) activeEntryIdState.getValue());

            Object rememberedDragState = composer2.rememberedValue();
            if (rememberedDragState == Composer.Companion.getEmpty()) {
                rememberedDragState = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(rememberedDragState);
            }
            MutableState dragState = (MutableState) rememberedDragState;

            Object rememberedDragPos = composer2.rememberedValue();
            if (rememberedDragPos == Composer.Companion.getEmpty()) {
                rememberedDragPos = ComposeStateUtils.mutableStateOf(ComposeUnits.offsetBox(ComposeUnits.offsetZero()));
                composer2.updateRememberedValue(rememberedDragPos);
            }
            MutableState dragPosState = (MutableState) rememberedDragPos;

            MutableState validationErrorState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(null)
            );
            MutableState flashKeyState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(null)
            );

            Object rememberedKeyBounds = composer2.rememberedValue();
            if (rememberedKeyBounds == Composer.Companion.getEmpty()) {
                rememberedKeyBounds = new LinkedHashMap();
                composer2.updateRememberedValue(rememberedKeyBounds);
            }
            Map keyBoundsMap = (Map) rememberedKeyBounds;
            MutableState rootCoordsState = (MutableState) ComposeStateUtils.remember(
                    composer2, () -> ComposeStateUtils.mutableStateOf(null)
            );

            boolean isCapturing = activeEntry != null || dragState.getValue() != null;
            int modifierMask = KeybindsManagerScreen.rememberUiValue(isCapturing, composer2, 0);

            Key currentFlashKey = KeybindsManagerScreen.resolveKeySecondary(flashKeyState);
            Object rememberedFlashTask = composer2.rememberedValue();
            if (rememberedFlashTask == Composer.Companion.getEmpty()) {
                rememberedFlashTask = new KeybindsTasksAndAdapters.FlashKeyClearTask(flashKeyState, null);
                composer2.updateRememberedValue(rememberedFlashTask);
            }
            EffectsKt.LaunchedEffect(currentFlashKey, (Function2) rememberedFlashTask, composer2, 0);

            KeybindsManagerScreen.KeybindValidationError currentError =
                    KeybindsManagerScreen.resolveUiStateSecondary(validationErrorState);
            Object rememberedErrorTask = composer2.rememberedValue();
            if (rememberedErrorTask == Composer.Companion.getEmpty()) {
                rememberedErrorTask = new KeybindsTasksAndAdapters.ValidationErrorClearTask(validationErrorState, null);
                composer2.updateRememberedValue(rememberedErrorTask);
            }
            EffectsKt.LaunchedEffect(
                    currentError, (Function2) rememberedErrorTask, composer2, ConflictInfo.COMPOSE_STABILITY
            );

            Modifier rootBg = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    ThemeColors.INSTANCE.surface(composer2, 6), null, 2
            );
            Object rememberedRootCoords = composer2.rememberedValue();
            if (rememberedRootCoords == Composer.Companion.getEmpty()) {
                rememberedRootCoords = (Function1) (coords -> KeybindsManagerScreen.resolveUiState(
                        rootCoordsState, (LayoutCoordinates) coords
                ));
                composer2.updateRememberedValue(rememberedRootCoords);
            }
            MeasurePolicy rootBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, rootBoxPolicy,
                    OnGloballyPositionedModifierKt.onGloballyPositioned(rootBg, (Function1) rememberedRootCoords)
            );

            MeasurePolicy outerColPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, outerColPolicy, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            ColumnScope outerColScope = ColumnScopeInstance.INSTANCE;

            Function3 leftHeaderSlot = ComposableLambdaKt.rememberComposableLambda(
                    984705968, true,
                    (Function3) (rScope, c, num) -> KeybindsManagerScreen.renderContentAlt(
                            conflictSummaries, (RowScope) rScope, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            Function3 rightHeaderSlot = ComposableLambdaKt.rememberComposableLambda(
                    -619297905, true,
                    (Function3) (rScope, c, num) -> KeybindsManagerScreen.renderContent(
                            layoutStandard, layoutSetting, (RowScope) rScope, (Composer) c, ((Number) num).intValue()
                    ),
                    composer2, 54
            );
            NebulaUiPrimitives.renderSectionExtra(null, leftHeaderSlot, rightHeaderSlot, composer2, 432, 1);

            MeasurePolicy mainRowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, mainRowPolicy,
                    ComposeLayout.fillMaxWidth(
                            ComposeLayout.columnWeight(outerColScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                    )
            );
            RowScope mainRowScope = RowScopeInstance.INSTANCE;

            MeasurePolicy leftPanePolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, leftPanePolicy,
                    ComposeLayout.fillMaxHeight(
                            ComposeLayout.rowWeight(mainRowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                    )
            );
            ColumnScope leftPaneScope = ColumnScopeInstance.INSTANCE;

            String activeDisplayName = activeEntry != null ? activeEntry.getDisplayName() : null;
            KeybindsManagerScreen.BindDrag currentDrag = (KeybindsManagerScreen.BindDrag) dragState.getValue();
            String draggedDisplayName = currentDrag != null ? currentDrag.getName() : null;
            Object rememberedCancel = composer2.rememberedValue();
            if (rememberedCancel == Composer.Companion.getEmpty()) {
                rememberedCancel = (Function0) () -> KeybindsManagerScreen.resolveUiStateExtended(activeEntryIdState);
                composer2.updateRememberedValue(rememberedCancel);
            }
            KeybindsInspectorPanelUi.renderStatusBanner(
                    activeDisplayName, draggedDisplayName, modifierMask, currentError,
                    (Function0) rememberedCancel, composer2, 24576 | (ConflictInfo.COMPOSE_STABILITY << 9)
            );

            Key selectedKey = (Key) selectedKeyState.getValue();
            Key activeBoundKey = resolveActiveEntryBoundKey(activeEntry);
            Key dragTargetKey = currentDrag != null ? currentDrag.getTarget() : null;
            KeyboardInteractionState interactionState = new KeyboardInteractionState(
                    selectedKey, activeBoundKey, dragTargetKey, currentFlashKey, matchingKeySet, isCapturing
            );

            boolean keyClickChanged = composer2.changedInstance(activeEntry) | composer2.changedInstance(editorState);
            Object rememberedKeyClick = composer2.rememberedValue();
            if (keyClickChanged || rememberedKeyClick == Composer.Companion.getEmpty()) {
                rememberedKeyClick = (Function1) (key -> KeybindsManagerScreen.resolveTarget(
                        activeEntry, editorState, activeEntryIdState, flashKeyState,
                        validationErrorState, selectedKeyState, (Key) key
                ));
                composer2.updateRememberedValue(rememberedKeyClick);
            }
            KeyboardLayoutVisualizer.renderSection(
                    layoutStandard, conflictSummaries, extraBoundKeys, interactionState, keyBoundsMap,
                    (Function1) rememberedKeyClick,
                    ComposeLayout.paddingLTRB(
                            Modifier.Companion, ComposeUnits.dp(24.0F), 0.0F,
                            ComposeUnits.dp(24.0F), ComposeUnits.dp(20.0F), 2
                    ),
                    composer2, 1572864 | (KeyboardInteractionState.STABILITY_FLAGS << 9), 0
            );
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);

            KeybindConflictSummary selectedSummary =
                    selectedKey != null ? (KeybindConflictSummary) conflictSummaries.get(selectedKey) : null;
            List selectedKeyBinds = selectedSummary != null ? selectedSummary.getEntries() : CollectionsKt.emptyList();

            Object rememberedAssignRef = composer2.rememberedValue();
            if (editorChanged || rememberedAssignRef == Composer.Companion.getEmpty()) {
                KFunction assignRef = new KeybindsTasksAndAdapters.AssignKeybindRef(editorState);
                composer2.updateRememberedValue(assignRef);
                rememberedAssignRef = assignRef;
            }
            Object rememberedUnbindSingle = composer2.rememberedValue();
            if (editorChanged || rememberedUnbindSingle == Composer.Companion.getEmpty()) {
                rememberedUnbindSingle = (Function1) (entry -> {
                    editorState.clearKeybind((KeybindEntry) entry);
                    return Unit.INSTANCE;
                });
                composer2.updateRememberedValue(rememberedUnbindSingle);
            }
            Object rememberedUnbindAll = composer2.rememberedValue();
            if (editorChanged || rememberedUnbindAll == Composer.Companion.getEmpty()) {
                rememberedUnbindAll = (Function1) (entries -> KeybindsManagerScreen.resolveTarget(
                        editorState, (List) entries
                ));
                composer2.updateRememberedValue(rememberedUnbindAll);
            }
            boolean navChanged = composer2.changedInstance(navController) | composer2.changedInstance(moduleNavState);
            Object rememberedOpenSettings = composer2.rememberedValue();
            if (navChanged || rememberedOpenSettings == Composer.Companion.getEmpty()) {
                KFunction openSettingsRef = new KeybindsTasksAndAdapters.OpenEntrySettingsRef(navController, moduleNavState);
                composer2.updateRememberedValue(openSettingsRef);
                rememberedOpenSettings = openSettingsRef;
            }
            KeybindsInspectorPanelUi.renderSelectedKeyInspector(
                    selectedKey, selectedKeyBinds, (Function2) rememberedAssignRef,
                    (Function1) rememberedUnbindSingle, (Function1) rememberedUnbindAll,
                    (Function1) rememberedOpenSettings,
                    ComposeLayout.fillMaxWidth(
                            ComposeLayout.columnWeight(leftPaneScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                    ),
                    composer2, 0, 0
            );
            composer2.endNode();

            Modifier verticalDiv = ComposeLayout.fillMaxHeight(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(1.0F)), 0.0F, 1
            );
            BoxKt.Box(
                    ComposeGraphics.backgroundDefault(verticalDiv, ThemeColors.INSTANCE.divider(composer2, 6), null, 2),
                    composer2, 0
            );

            Object rememberedOnSearch = composer2.rememberedValue();
            if (rememberedOnSearch == Composer.Companion.getEmpty()) {
                rememberedOnSearch = (Function1) (str -> KeybindsManagerScreen.resolveUiStatePrimary(
                        searchState, (String) str
                ));
                composer2.updateRememberedValue(rememberedOnSearch);
            }
            String activeId = (String) activeEntryIdState.getValue();
            String draggedId = currentDrag != null ? currentDrag.getEntryId() : null;

            Object rememberedOnEntrySelect = composer2.rememberedValue();
            if (rememberedOnEntrySelect == Composer.Companion.getEmpty()) {
                rememberedOnEntrySelect = (Function1) (entry -> KeybindsManagerScreen.resolveUiState(
                        validationErrorState, activeEntryIdState, selectedKeyState, (KeybindEntry) entry
                ));
                composer2.updateRememberedValue(rememberedOnEntrySelect);
            }
            boolean boundsChanged = composer2.changedInstance(keyBoundsMap);
            Object rememberedOnDragStart = composer2.rememberedValue();
            if (boundsChanged || rememberedOnDragStart == Composer.Companion.getEmpty()) {
                rememberedOnDragStart = (Function2) (entry, offset) -> KeybindsManagerScreen.resolveUiState(
                        dragPosState, activeEntryIdState, validationErrorState, keyBoundsMap, dragState,
                        (KeybindEntry) entry, (Offset) offset
                );
                composer2.updateRememberedValue(rememberedOnDragStart);
            }
            Object rememberedOnDragMove = composer2.rememberedValue();
            if (boundsChanged || rememberedOnDragMove == Composer.Companion.getEmpty()) {
                rememberedOnDragMove = (Function1) (offset -> KeybindsManagerScreen.resolveUiStateAlt(
                        dragPosState, keyBoundsMap, dragState, (Offset) offset
                ));
                composer2.updateRememberedValue(rememberedOnDragMove);
            }
            boolean dropChanged = composer2.changedInstance(visibleEntries) | composer2.changedInstance(editorState);
            Object rememberedOnDragEnd = composer2.rememberedValue();
            if (dropChanged || rememberedOnDragEnd == Composer.Companion.getEmpty()) {
                rememberedOnDragEnd = (Function0) () -> KeybindsManagerScreen.resolveItems(
                        visibleEntries, dragState, editorState, activeEntryIdState,
                        flashKeyState, validationErrorState, selectedKeyState
                );
                composer2.updateRememberedValue(rememberedOnDragEnd);
            }
            Function0 onDragCancel = (Function0) ComposeStateUtils.remember(
                    composer2, () -> (Function0) () -> KeybindsManagerScreen.resolveUiState(dragState)
            );
            KeybindsSidebarListUi.renderSidebarPanel(
                    visibleEntries, (String) searchState.getValue(), (Function1) rememberedOnSearch,
                    activeId, draggedId, (Function1) rememberedOnEntrySelect,
                    (Function2) rememberedOnDragStart, (Function1) rememberedOnDragMove,
                    (Function0) rememberedOnDragEnd, onDragCancel,
                    ComposeLayout.fillMaxHeight(
                            ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(300.0F)), 0.0F, 1
                    ),
                    composer2, 805503360, 6, 0
            );
            composer2.endNode();
            composer2.endNode();

            KeybindsManagerScreen.BindDrag activeDragChip = (KeybindsManagerScreen.BindDrag) dragState.getValue();
            if (activeDragChip == null) {
                composer2.startReplaceGroup(1813449993);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1813449994);
                Object rememberedOverlayOffset = composer2.rememberedValue();
                if (rememberedOverlayOffset == Composer.Companion.getEmpty()) {
                    rememberedOverlayOffset = (Function0) () -> KeybindsManagerScreen.resolveOffset(
                            dragPosState, rootCoordsState
                    );
                    composer2.updateRememberedValue(rememberedOverlayOffset);
                }
                KeybindsItemComponents.renderDragOverlayChip(
                        activeDragChip, modifierMask, (Function0) rememberedOverlayOffset, composer2, 384
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> KeybindsManagerScreen.renderContent(
                            idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
