package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function5;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

public final class ConfigShareEntryComponents {

    private ConfigShareEntryComponents() {
    }

    private static int dirtySharingEntryBit(Composer composer, SharingEntry entry, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(entry) : composer.changedInstance(entry);
        return changed ? 4 : 2;
    }

    private static boolean readBoolState(State state) {
        return (Boolean) state.getValue();
    }

    private static long readColorState(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static List filterEnabledEntries(List entries) {
        List enabled = new ArrayList();
        for (Object item : entries) {
            SharingEntry entry = (SharingEntry) item;
            if (entry.isEnabled()) {
                enabled.add(entry);
            }
        }
        return enabled;
    }

    public static int countSelectedEntries(List entries, Map selectionMap) {
        int selected = 0;
        for (Object item : entries) {
            SharingEntry entry = (SharingEntry) item;
            if (Objects.equals(selectionMap.get(entry.getKey()), true)) {
                selected++;
                if (selected < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return selected;
    }

    public static void toggleEntriesSelection(Map selectionMap, List entries) {
        List enabledEntries = filterEnabledEntries(entries);
        if (!enabledEntries.isEmpty() && areAllSelected(enabledEntries, selectionMap)) {
            for (Object item : entries) {
                SharingEntry entry = (SharingEntry) item;
                selectionMap.put(entry.getKey(), false);
            }
            return;
        }
        for (Object item : enabledEntries) {
            SharingEntry entry = (SharingEntry) item;
            selectionMap.put(entry.getKey(), true);
        }
    }

    private static boolean areAllSelected(List enabledEntries, Map selectionMap) {
        for (Object item : enabledEntries) {
            SharingEntry entry = (SharingEntry) item;
            if (!Objects.equals(selectionMap.get(entry.getKey()), true)) {
                return false;
            }
        }
        return true;
    }

    public static byte[] compressGzip(byte[] input) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream(input.length / 2);
            try (GZIPOutputStream gzipOutput = new GZIPOutputStream(output)) {
                gzipOutput.write(input);
            }
            return output.toByteArray();
        } catch (IOException ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    public static byte[] decompressGzipBounded(byte[] compressed, int maxBytes) {
        if (maxBytes < 0) {
            throw new IllegalArgumentException("Failed requirement.");
        }
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream(Math.min(compressed.length, 8192));
            try (GZIPInputStream gzipInput = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
                byte[] buffer = new byte[8192];
                while (true) {
                    int readCount = gzipInput.read(buffer);
                    if (readCount == -1) {
                        return output.toByteArray();
                    }
                    if (readCount > maxBytes - output.size()) {
                        throw new IllegalArgumentException("Decompressed data exceeds the size limit.");
                    }
                    output.write(buffer, 0, readCount);
                }
            }
        } catch (IOException ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable][androidx.compose.ui.UiComposable]]")
    public static void renderGroupCard(
            String headerTitle, Function3 headerActions, Function3 cardContent,
            Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1963401507);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(headerTitle) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changedInstance(headerActions) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(cardContent) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                headerActions = null;
            }
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getStart(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, Modifier.Companion);
            if (headerTitle != null) {
                composer2.startReplaceGroup(1000807297);
                Modifier headerModifier = ComposeLayout.paddingLTRB(
                        ComposeLayout.heightIn(
                                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                ComposeUnits.dp(18.0F), 0.0F, 2
                        ),
                        ComposeUnits.dp(4.0F), 0.0F, ComposeUnits.dp(16.0F), 0.0F, 10
                );
                MeasurePolicy headerPolicy = RowKt.rowMeasurePolicy(
                        ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                        Alignment.Companion.getCenterVertically(), composer2, 54
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, headerPolicy, headerModifier);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                NebulaUiPrimitives.renderSection(
                        headerTitle, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                        composer2, 14 & index, 0
                );
                if (headerActions == null) {
                    composer2.startReplaceGroup(709388803);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(299978174);
                    headerActions.invoke(rowScope, composer2, 6 | (112 & index));
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1001230447);
                composer2.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSectionExtra(null, cardContent, composer2, 112 & (index >> 3), 1);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Function3 capturedActions = headerActions;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ConfigShareDialog.renderPanelSecondary(
                            headerTitle, capturedActions, cardContent, idx, defaultFlags,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static void renderEntryRow(
            SharingEntry sharingEntry, boolean selected, Function0 onClick,
            Function5 rowContent, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(3951345);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtySharingEntryBit(composer2, sharingEntry, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(selected) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(onClick) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(rowContent) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Object rememberedInteraction = composer2.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);

            long targetBg;
            if (sharingEntry.isEnabled() && readBoolState(hoveredState)) {
                composer2.startReplaceGroup(-497710556);
                targetBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-497709572);
                composer2.endReplaceGroup();
                targetBg = ComposeGraphics.colorTransparent();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    targetBg, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12
            );
            PointerIcon pointerIcon = sharingEntry.isEnabled()
                    ? PointerIcon.Companion.getHand()
                    : PointerIcon.Companion.getDefault();
            Modifier bgMod = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), readColorState(bgColorState), null, 2
            );
            Modifier clickMod = ComposeInteraction.clickable(
                    bgMod, interactionSource, null, sharingEntry.isEnabled(), null, null, onClick, 24
            );
            Modifier rowModifier = ComposeLayout.paddingHV(
                    ComposeInteraction.pointerHoverIcon(clickMod, pointerIcon, false, 2),
                    ComposeUnits.dp(16.0F), ComposeUnits.dp(11.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                    Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            rowContent.invoke(
                    rowScope, sharingEntry, selected, composer2,
                    6 | (112 & (index << 3)) | (896 & (index << 3)) | (7168 & index)
            );
            NebulaUiPrimitives.renderSection(
                    selected, null, null, sharingEntry.isEnabled(), false, composer2, 48 | (14 & (index >> 3)), 20
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ConfigShareDialog.renderPanelEntry(
                            sharingEntry, selected, onClick, rowContent, idx,
                            (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderGroupHeaderActions(
            List groupEntries, Map selectionMap, State filteredState, Function1 groupKeySelector,
            String groupKey, RowScope rowScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            List enabledEntries = filterEnabledEntries(groupEntries);
            int selectedCount = countSelectedEntries(enabledEntries, selectionMap);
            String countText = selectedCount + " / " + groupEntries.size();
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long countColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    countText, null, countColor, null, TextUnitKt.getSp(11), null, null, null,
                    0L, null, null, TextUnitKt.getSp(14), 0, false, 0, 0, null, bodyStyle, composer, 24576, 48, 129002
            );
            boolean allSelected = !enabledEntries.isEmpty() && selectedCount == enabledEntries.size();
            boolean partiallySelected = selectedCount >= 1 && selectedCount < enabledEntries.size();
            boolean hasEnabled = !enabledEntries.isEmpty();
            boolean callbackChanged = composer.changedInstance(selectionMap)
                    | composer.changed(filteredState)
                    | composer.changed(groupKeySelector)
                    | composer.changed(groupKey);
            Object rememberedToggle = composer.rememberedValue();
            if (callbackChanged || rememberedToggle == Composer.Companion.getEmpty()) {
                rememberedToggle = (Function1) (boolVal -> ConfigShareDialog.resolveEntries(
                        selectionMap, filteredState, groupKeySelector, groupKey, ((Boolean) boolVal).booleanValue()
                ));
                composer.updateRememberedValue(rememberedToggle);
            }
            NebulaUiPrimitives.renderSection(
                    allSelected, (Function1) rememberedToggle, null, hasEnabled, partiallySelected, composer, 0, 4
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit renderGroupEntriesColumn(
            List groupEntries, Map selectionMap, Function5 rowContent,
            ColumnScope columnScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            int entryIdx = 0;
            for (Object item : groupEntries) {
                int currentIdx = entryIdx++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                SharingEntry sharingEntry = (SharingEntry) item;
                composer.startMovableGroup(-156687044, sharingEntry.getKey());
                if (currentIdx > 0) {
                    composer.startReplaceGroup(-156685072);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-562222845);
                    composer.endReplaceGroup();
                }
                boolean selected = Objects.equals(selectionMap.get(sharingEntry.getKey()), true);
                boolean clickChanged = composer.changedInstance(selectionMap) | composer.changedInstance(sharingEntry);
                Object rememberedClick = composer.rememberedValue();
                if (clickChanged || rememberedClick == Composer.Companion.getEmpty()) {
                    rememberedClick = (Function0) () -> ConfigShareDialog.registerEntries(selectionMap, sharingEntry);
                    composer.updateRememberedValue(rememberedClick);
                }
                renderEntryRow(sharingEntry, selected, (Function0) rememberedClick, rowContent, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
