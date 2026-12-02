package zip.nebula.client.ui.widget.input.dropdown;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.FocusInteractionKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.MultiSelectDropdownWidget;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class MultiSelectMenuUi {

    private MultiSelectMenuUi() {
    }

    private static List<Integer> filterAndSortOptionIndices(String[] optionLabels, String query, boolean sortByLabel) {
        boolean blank = StringsKt.isBlank(query);
        String trimmed = StringsKt.trim(query).toString();
        List<Integer> matching = new ArrayList<>();
        for (int i = 0; i < optionLabels.length; i++) {
            if (blank || StringsKt.contains(MultiSelectDropdownWidget.formatOptionLabel(optionLabels[i]), trimmed, true)) {
                matching.add(i);
            }
        }
        if (!sortByLabel) {
            return matching;
        }
        Comparator<Integer> indexComparator = (a, b) -> MultiSelectDropdownWidget.ENTRY_COMPARATOR.compare(
            MultiSelectDropdownWidget.formatOptionLabel(optionLabels[a]),
            MultiSelectDropdownWidget.formatOptionLabel(optionLabels[b])
        );
        return CollectionsKt.sortedWith(matching, indexComparator);
    }

    private static boolean areAllFilteredSelected(List filteredIndices, Set selectedSet) {
        if (filteredIndices.isEmpty()) {
            return false;
        }
        for (Object item : filteredIndices) {
            if (!selectedSet.contains(((Number) item).intValue())) {
                return false;
            }
        }
        return true;
    }

    public static void renderDropdownPanel(
        String[] optionLabels,
        Set selectedSet,
        List optionMetadata,
        Function1 onToggleIndex,
        Function1 onBatchUpdate,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1796133550);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(optionLabels) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            boolean setChanged = (idx & 64) == 0
                ? composer2.changed(selectedSet)
                : composer2.changedInstance(selectedSet);
            index |= setChanged ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            boolean metaChanged = (idx & 512) == 0
                ? composer2.changed(optionMetadata)
                : composer2.changedInstance(optionMetadata);
            index |= metaChanged ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(onToggleIndex) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(onBatchUpdate) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(modifier) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 32) != 0) {
                modifier = Modifier.Companion;
            }
            boolean showSearchAndSort = optionLabels.length > 12;
            MutableState queryState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf("")
            );
            String query = (String) queryState.getValue();
            boolean filterDepsChanged = composer2.changed(query) | composer2.changed(optionLabels);
            Object cachedIndices = composer2.rememberedValue();
            if (filterDepsChanged || cachedIndices == Composer.Companion.getEmpty()) {
                cachedIndices = filterAndSortOptionIndices(
                    optionLabels, (String) queryState.getValue(), showSearchAndSort
                );
                composer2.updateRememberedValue(cachedIndices);
            }
            final List filteredIndices = (List) cachedIndices;
            final boolean allFilteredChecked = areAllFilteredSelected(filteredIndices, selectedSet);
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);

            RouteDropdownMenu.renderPanel(
                modifier,
                ComposableLambdaKt.rememberComposableLambda(
                    2034928152,
                    true,
                    (Function3) (columnScope, composer, number) -> renderPanelBody(
                        filteredIndices, showSearchAndSort, selectedSet, allFilteredChecked,
                        onBatchUpdate, queryState, scrollState, optionLabels, optionMetadata, onToggleIndex,
                        (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48 | 14 & index >> 15,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderDropdownPanel(
                    optionLabels, selectedSet, optionMetadata, onToggleIndex, onBatchUpdate,
                    capturedMod, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit renderPanelBody(
        List filteredIndices,
        boolean showSearch,
        Set selectedSet,
        boolean allFilteredChecked,
        Function1 onBatchUpdate,
        MutableState queryState,
        ScrollState scrollState,
        String[] optionLabels,
        List optionMetadata,
        Function1 onToggleIndex,
        ColumnScope columnScope,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier headerRowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy headerPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerPolicy, headerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            if (showSearch) {
                composer2.startReplaceGroup(-1172332170);
                String currentQuery = (String) queryState.getValue();
                Function1 onQueryChange = (Function1) ComposeStateUtils.remember(
                    composer2,
                    () -> (Function1) (str -> {
                        queryState.setValue((String) str);
                        return Unit.INSTANCE;
                    })
                );
                renderSearchInput(
                    currentQuery, onQueryChange,
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(260.0F)), composer2, 432, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1172132282);
                composer2.endReplaceGroup();
            }

            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);

            String countLabel = selectedSet.size() + " selected";
            long countColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                countLabel, null, countColor, null, TextUnitKt.getSp(12), null, null, null,
                0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 0, 131050
            );

            String batchTitle = allFilteredChecked ? "Uncheck all" : "Check all";
            String batchIcon = allFilteredChecked ? "square-slash" : "check";
            boolean hasItems = !filteredIndices.isEmpty();
            boolean batchDepsChanged = composer2.changedInstance(filteredIndices) | composer2.changed(onBatchUpdate);
            Function0 batchAction = (Function0) ComposeStateUtils.remember(
                composer2,
                batchDepsChanged,
                () -> (Function0) (() -> {
                    Set targetSet = CollectionsKt.toSet(filteredIndices);
                    onBatchUpdate.invoke(
                        (Function1) (current -> MultiSelectDropdownWidget.toggleBatchInSet(targetSet, (Set) current))
                    );
                    return Unit.INSTANCE;
                })
            );
            RouteDropdownMenu.renderPanel(batchTitle, batchIcon, hasItems, batchAction, false, composer2, 0, 16);
            composer2.endNode();

            if (filteredIndices.isEmpty()) {
                composer2.startReplaceGroup(-917525049);
                String emptyMsg = "No options match \"" + StringsKt.trim((String) queryState.getValue()).toString() + "\"";
                long emptyColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                Modifier emptyMod = ComposeLayout.paddingHVDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 0.0F, ComposeUnits.dp(18.0F), 1
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    emptyMsg, emptyMod, emptyColor, null, TextUnitKt.getSp(13), null, null, null,
                    0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24624, 0, 131048
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-917137828);
                Modifier scrollBoxMod = ComposeLayout.heightIn(
                    Modifier.Companion, 0.0F, MultiSelectDropdownWidget.FALLBACK_FACTOR, 1
                );
                MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, scrollBoxMod);
                BoxScope boxScope = BoxScopeInstance.INSTANCE;

                Modifier scrollableMod = ComposeLayout.verticalScroll(
                    RouteDropdownMenu.renderPanel(Modifier.Companion, scrollState, composer2, 6),
                    scrollState, false, null, false, 14
                );
                float endPad = scrollState.getMaxValue() > 0 ? ComposeUnits.dp(12.0F) : ComposeUnits.dp(0.0F);
                MultiSelectChipsUi.renderAdaptiveGrid(
                    ComposeLayout.paddingLTRB(scrollableMod, 0.0F, 0.0F, endPad, 0.0F, 11),
                    0.0F,
                    ComposableLambdaKt.rememberComposableLambda(
                        233765251,
                        true,
                        (Function2) (composer, number) -> renderGridItems(
                            filteredIndices, optionLabels, selectedSet, optionMetadata, onToggleIndex,
                            (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    384,
                    2
                );
                ThemedScrollbars.renderVerticalScrollStateBar(
                    boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp(0.0F), composer2, 196614, 14
                );
                composer2.endNode();
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderGridItems(
        List filteredIndices,
        String[] optionLabels,
        Set selectedSet,
        List optionMetadata,
        Function1 onToggleIndex,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            for (Object item : filteredIndices) {
                final int optionIndex = ((Number) item).intValue();
                composer.startMovableGroup(-524239929, optionIndex);
                String rawOption = optionLabels[optionIndex];
                boolean isSelected = selectedSet.contains(optionIndex);
                boolean depsChanged = composer.changed(onToggleIndex) | composer.changed(optionIndex);
                Object cachedToggle = composer.rememberedValue();
                if (depsChanged || cachedToggle == Composer.Companion.getEmpty()) {
                    Function0 toggleFn = () -> {
                        onToggleIndex.invoke(optionIndex);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(toggleFn);
                    cachedToggle = toggleFn;
                }
                MultiSelectChipsUi.renderOptionChip(
                    rawOption, isSelected, optionMetadata, (Function0) cachedToggle, true, composer, 24576, 0
                );
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderSearchInput(
        String query,
        Function1 onQueryChange,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(564933253);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(query) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(onQueryChange) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State focusedState = FocusInteractionKt.collectIsFocusedAsState(interactionSource, composer2, 6);
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);

            long borderTarget;
            if ((Boolean) focusedState.getValue()) {
                composer2.startReplaceGroup(1734989970);
                borderTarget = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if ((Boolean) hoveredState.getValue()) {
                composer2.startReplaceGroup(1734992055);
                borderTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1734993676);
                borderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderTarget, null, null, null, composer2, 0, 14
            );

            Modifier fieldBoxMod = ComposeLayout.paddingHVDefault(
                ComposeInteraction.hoverable(
                    ComposeGraphics.border(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.height(modifier, ComposeUnits.dp(30.0F)),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                            ),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                            null, 2
                        ),
                        ComposeUnits.dp(1.0F),
                        ComposeGraphics.colorUnbox((Color) borderColorState.getValue()),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))
                    ),
                    interactionSource, false, 2
                ),
                ComposeUnits.dp(10.0F), 0.0F, 2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, fieldBoxMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Painter searchPainter = ComposeImageResources.rememberIconPainter("search", composer2, 6);
            long iconTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                searchPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                iconTint, composer2, 432 | Painter.$stable, 0
            );

            Modifier innerBoxMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false), innerBoxMod
            );
            if (query.isEmpty()) {
                composer2.startReplaceGroup(-469136120);
                long placeholderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Search options...", null, placeholderColor, null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24582, 0, 131050
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-468896397);
                composer2.endReplaceGroup();
            }

            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                TextUnitKt.getSp(12),
                null, null, null, null, null, 0L, null, null, null, 0L, null, null, null,
                0, 0, 0L, null, null, null, 0, 0, null, 16777212, null
            );
            SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ThemeColors.INSTANCE.primary(composer2, 6), null
            );
            BasicTextFieldKt.BasicTextField(
                query, onQueryChange, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                false, false, textStyle, null, null, true, 0, 0, null, null,
                interactionSource, cursorBrush, null,
                composer2, 100663680 | 14 & index | 112 & index, 3072, 40664
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSearchInput(
                    query, onQueryChange, capturedMod,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }
}
