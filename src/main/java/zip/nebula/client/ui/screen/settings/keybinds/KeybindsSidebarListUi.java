package zip.nebula.client.ui.screen.settings.keybinds;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.KeyboardLayoutVisualizer;
import zip.nebula.client.ui.screen.settings.KeybindsManagerScreen;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.input.KeybindFilterMode;
import zip.nebula.client.ui.widget.input.SearchInputField;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class KeybindsSidebarListUi {

    private KeybindsSidebarListUi() {
    }

    private static int dirtyListSlot0Bit(Composer composer, List list, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(list) : composer.changedInstance(list);
        return changed ? 4 : 2;
    }

    private static int dirtyEntrySlot0Bit(Composer composer, KeybindEntry entry, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(entry) : composer.changedInstance(entry);
        return changed ? 4 : 2;
    }

    private static boolean readBoolState(State state) {
        return (Boolean) state.getValue();
    }

    private static long readColorState(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static List filterEntriesByQuery(List entries, String trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            return entries;
        }
        List matched = new ArrayList();
        for (Object item : entries) {
            KeybindEntry entry = (KeybindEntry) item;
            if (entry.matchesSearchQuery(trimmedQuery)) {
                matched.add(entry);
            }
        }
        return matched;
    }

    private static LinkedHashMap groupEntriesByModeAndCategory(List entries, KeybindFilterMode mode) {
        LinkedHashMap grouped = new LinkedHashMap();
        for (Object item : entries) {
            KeybindEntry entry = (KeybindEntry) item;
            if (!mode.canHandleContext(entry)) {
                continue;
            }
            String category = entry.getCategoryName();
            List bucket = (List) grouped.get(category);
            if (bucket == null) {
                bucket = new ArrayList();
                grouped.put(category, bucket);
            }
            bucket.add(entry);
        }
        return grouped;
    }

    private static List buildFilterModeChipItems(List queryFilteredEntries) {
        Iterable modes = KeybindFilterMode.getEntries();
        List chips = new ArrayList(CollectionsKt.collectionSizeOrDefault(modes, 10));
        for (Object item : modes) {
            KeybindFilterMode mode = (KeybindFilterMode) item;
            int count = countMatchingMode(queryFilteredEntries, mode);
            chips.add(new ChipItem(mode.name(), mode.getLabel() + " " + count));
        }
        return chips;
    }

    private static int countMatchingMode(List entries, KeybindFilterMode mode) {
        int count = 0;
        for (Object item : entries) {
            if (mode.canHandleContext((KeybindEntry) item)) {
                if (++count < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return count;
    }

    @Composable
    public static void renderSidebarPanel(
            List list, String str2, Function1 callback, String str3, String str4, Function1 callback2,
            Function2 block, Function1 callback3, Function0 action, Function0 action2, Modifier modifier,
            Composer composer2, int idx, int changed, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-481861800);
        int index = idx;
        int index2 = changed;
        if ((idx & 6) == 0) {
            index = idx | dirtyListSlot0Bit(composer2, list, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(str3) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(str4) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback2) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(block) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(callback3) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(action) ? 67108864 : 33554432;
        }
        if ((idx & 805306368) == 0) {
            index |= composer2.changedInstance(action2) ? 536870912 : 268435456;
        }
        if ((defaultFlags & 1024) != 0) {
            index2 = changed | 6;
        } else if ((changed & 6) == 0) {
            index2 = changed | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 3) != 2, index & 1)) {
            if ((defaultFlags & 1024) != 0) {
                modifier = Modifier.Companion;
            }
            Object rememberedModeState = composer2.rememberedValue();
            if (rememberedModeState == Composer.Companion.getEmpty()) {
                rememberedModeState = ComposeStateUtils.mutableStateOf(KeybindFilterMode.All);
                composer2.updateRememberedValue(rememberedModeState);
            }
            MutableState filterModeState = (MutableState) rememberedModeState;
            String trimmedQuery = StringsKt.trim(str2).toString();

            boolean queryChanged = ((index & 14) == 4 || ((index & 8) != 0 && composer2.changed(list)))
                    | composer2.changed(trimmedQuery);
            Object rememberedFiltered = composer2.rememberedValue();
            if (queryChanged || rememberedFiltered == Composer.Companion.getEmpty()) {
                rememberedFiltered = filterEntriesByQuery(list, trimmedQuery);
                composer2.updateRememberedValue(rememberedFiltered);
            }
            List queryFiltered = (List) rememberedFiltered;

            KeybindFilterMode activeMode = (KeybindFilterMode) filterModeState.getValue();
            boolean groupedChanged = composer2.changed(queryFiltered) | composer2.changed(activeMode.ordinal());
            Object rememberedGrouped = composer2.rememberedValue();
            if (groupedChanged || rememberedGrouped == Composer.Companion.getEmpty()) {
                rememberedGrouped = groupEntriesByModeAndCategory(queryFiltered, activeMode);
                composer2.updateRememberedValue(rememberedGrouped);
            }
            LinkedHashMap groupedEntries = (LinkedHashMap) rememberedGrouped;

            int colFlags = 14 & index2;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(),
                    composer2, (14 & (colFlags >> 3)) | (112 & (colFlags >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            composer2.startReplaceGroup(1453299063);
            Modifier searchPad = ComposeLayout.paddingLTRB(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(16.0F), ComposeUnits.dp(10.0F), ComposeUnits.dp(16.0F), 0.0F, 8
            );
            SearchInputField.renderSection(
                    str2, callback, "Search keybinds...", searchPad,
                    composer2, 384 | (14 & (index >> 3)) | (112 & (index >> 3)), 0
            );

            List chipItems = buildFilterModeChipItems(queryFiltered);
            Object rememberedModeSelect = composer2.rememberedValue();
            if (rememberedModeSelect == Composer.Companion.getEmpty()) {
                rememberedModeSelect = (Function1) (str -> KeybindsManagerScreen.resolveUiStateAlt(
                        filterModeState, (String) str
                ));
                composer2.updateRememberedValue(rememberedModeSelect);
            }
            Modifier chipBarMod = ComposeLayout.paddingHV(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(16.0F), ComposeUnits.dp(10.0F)
            );
            CustomScrollbarContainer.renderSection(
                    chipItems, activeMode.name(), (Function1) rememberedModeSelect, chipBarMod, composer2, 3456, 0
            );
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);

            if (groupedEntries.isEmpty()) {
                composer2.startReplaceGroup(1453956014);
                String emptyDesc = trimmedQuery.isEmpty()
                        ? "Nothing in this filter."
                        : "Nothing matches \"" + trimmedQuery + "\".";
                NebulaUiPrimitives.renderSectionAlt("search", "No keybinds", emptyDesc, null, null, composer2, 54, 24);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1454219328);
                composer2.endReplaceGroup();
                LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                Modifier listBoxMod = ComposeLayout.fillMaxWidth(
                        ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                );
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, listBoxMod);
                BoxScope boxScope = BoxScopeInstance.INSTANCE;

                PaddingValues pad = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(
                        0.0F, 0.0F, 0.0F, ComposeUnits.dp(12.0F), 7, null
                );
                boolean listChanged = composer2.changedInstance(groupedEntries)
                        | ((index & 7168) == 2048)
                        | ((index & 57344) == 16384)
                        | ((index & 458752) == 131072)
                        | ((index & 3670016) == 1048576)
                        | ((index & 29360128) == 8388608)
                        | ((index & 234881024) == 67108864)
                        | ((index & 1879048192) == 536870912);
                Object rememberedBuilder = composer2.rememberedValue();
                if (listChanged || rememberedBuilder == Composer.Companion.getEmpty()) {
                    rememberedBuilder = (Function1) (scope -> KeybindsManagerScreen.resolveOrderedMap(
                            groupedEntries, str3, str4, callback2, block, callback3, action, action2,
                            (LazyListScope) scope
                    ));
                    composer2.updateRememberedValue(rememberedBuilder);
                }
                LazyDslKt.LazyColumn(
                        ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                        lazyListState, pad, false, null, null, null, false, null, null,
                        (Function1) rememberedBuilder, composer2, 390, 0, 1016
                );
                ThemedScrollbars.renderVerticalLazyListScrollbar(
                        boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 6, 62
                );
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier cMod = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> KeybindsManagerScreen.renderContent(
                            list, str2, callback, str3, str4, callback2, block, callback3,
                            action, action2, cMod, idx, changed, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderSidebarEntryRow(
            KeybindEntry keybindEntry, boolean flag, boolean flag2, Function0 action, Function1 callback,
            Function1 callback2, Function0 action2, Function0 action3, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(590947962);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyEntrySlot0Bit(composer2, keybindEntry, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback2) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(action2) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(action3) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            Object rememberedInteraction = composer2.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long primary = ThemeColors.INSTANCE.primary(composer2, 6);

            Object rememberedCoords = composer2.rememberedValue();
            if (rememberedCoords == Composer.Companion.getEmpty()) {
                rememberedCoords = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(rememberedCoords);
            }
            MutableState coordsState = (MutableState) rememberedCoords;

            State dragStartState = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & (index >> 12));
            State dragMoveState = SnapshotStateKt.rememberUpdatedState(callback2, composer2, 14 & (index >> 15));
            State dragEndState = SnapshotStateKt.rememberUpdatedState(action2, composer2, 14 & (index >> 18));
            State dragCancelState = SnapshotStateKt.rememberUpdatedState(action3, composer2, 14 & (index >> 21));

            long bgTarget;
            if (flag) {
                composer2.startReplaceGroup(965336749);
                composer2.endReplaceGroup();
                bgTarget = ComposeGraphics.colorWithAlpha(primary, 0.12F);
            } else if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(965338829);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(965340293);
                composer2.endReplaceGroup();
                bgTarget = ComposeGraphics.colorTransparent();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    bgTarget, null, null, null, composer2, 0, 14
            );

            long nameTarget;
            if (flag) {
                composer2.startReplaceGroup(965342880);
                composer2.endReplaceGroup();
                nameTarget = primary;
            } else {
                composer2.startReplaceGroup(965343653);
                nameTarget = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            State nameColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    nameTarget, null, null, null, composer2, 0, 14
            );

            boolean dragFlagChanged = (index & 896) == 256;
            Object rememberedAlpha = composer2.rememberedValue();
            if (dragFlagChanged || rememberedAlpha == Composer.Companion.getEmpty()) {
                rememberedAlpha = (Function1) (layer -> KeybindsManagerScreen.resolveEnabled(
                        flag2, (GraphicsLayerScope) layer
                ));
                composer2.updateRememberedValue(rememberedAlpha);
            }
            Modifier baseRowMod = ComposeGraphics.backgroundDefault(
                    GraphicsLayerModifierKt.graphicsLayer(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            (Function1) rememberedAlpha
                    ),
                    readColorState(bgColorState), null, 2
            );

            Object rememberedPositioned = composer2.rememberedValue();
            if (rememberedPositioned == Composer.Companion.getEmpty()) {
                rememberedPositioned = (Function1) (coords -> KeybindsManagerScreen.resolveUiStatePrimaryAlt(
                        coordsState, (LayoutCoordinates) coords
                ));
                composer2.updateRememberedValue(rememberedPositioned);
            }
            Modifier posRowMod = OnGloballyPositionedModifierKt.onGloballyPositioned(
                    baseRowMod, (Function1) rememberedPositioned
            );

            boolean handlerChanged = composer2.changed(dragStartState)
                    | composer2.changed(dragEndState)
                    | composer2.changed(dragCancelState)
                    | composer2.changed(dragMoveState);
            Object rememberedHandler = composer2.rememberedValue();
            if (handlerChanged || rememberedHandler == Composer.Companion.getEmpty()) {
                rememberedHandler = new KeybindsTasksAndAdapters.EntryDragHandler(
                        coordsState, dragStartState, dragEndState, dragCancelState, dragMoveState
                );
                composer2.updateRememberedValue(rememberedHandler);
            }
            Modifier rowMod = ComposeLayout.paddingHV(
                    ComposeInteraction.pointerHoverIcon(
                            ComposeInteraction.clickable(
                                    SuspendingPointerInputFilterKt.pointerInput(
                                            posRowMod, keybindEntry.getEntryId(),
                                            (PointerInputEventHandler) rememberedHandler
                                    ),
                                    interactionSource, null, false, null, null, action, 28
                            ),
                            PointerIcon.Companion.getHand(), false, 2
                    ),
                    ComposeUnits.dp(16.0F), ComposeUnits.dp(8.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, colPolicy, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    keybindEntry.getDisplayName(), null, readColorState(nameColorState), null,
                    TextUnitKt.getSp(13), null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 24960, 110570
            );
            if (!keybindEntry.getSubCategory().isEmpty()) {
                composer2.startReplaceGroup(-462231386);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        keybindEntry.getSubCategory(), null,
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F),
                        null, TextUnitKt.getSp(11), null, null, null, 0L, null, null, 0L,
                        ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 24960, 110570
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-461913822);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            if (keybindEntry.getBoundKey().isState()) {
                composer2.startReplaceGroup(-1395108129);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Not bound", null,
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F),
                        null, TextUnitKt.getSp(11), null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24582, 24576, 114666
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1394858672);
                long chipColor;
                if (keybindEntry.getBoundKey().getModifiers() == 0) {
                    composer2.startReplaceGroup(-1014822628);
                    composer2.endReplaceGroup();
                    chipColor = primary;
                } else {
                    composer2.startReplaceGroup(-1014822233);
                    chipColor = KeyboardLayoutVisualizer.rememberUiValue(composer2, 0);
                    composer2.endReplaceGroup();
                }
                NebulaUiPrimitives.renderSection(keybindEntry.getBoundKey().getText(), chipColor, null, composer2, 0, 4);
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
                            keybindEntry, flag, flag2, action, callback, callback2, action2, action3, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
