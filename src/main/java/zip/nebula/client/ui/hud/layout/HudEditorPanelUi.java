package zip.nebula.client.ui.hud.layout;

import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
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
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.SearchInputField;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class HudEditorPanelUi {

    private HudEditorPanelUi() {
    }

    private static long packOffset(float x, float y) {
        long rawX = (long) Float.floatToRawIntBits(x);
        long rawY = (long) Float.floatToRawIntBits(y);
        return ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL);
    }

    static Unit drawSnapGuideLines(List verticalGuides, List horizontalGuides, long guideColor, DrawScope drawScope) {
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float maxW = Float.intBitsToFloat((int) (scopeSize >> 32));
        float maxH = Float.intBitsToFloat((int) (scopeSize & 0xFFFFFFFFL));
        for (Object item : verticalGuides) {
            float x = KotlinReflectBridge.unboxFloat(item);
            ComposeGraphics.drawLine(
                drawScope, guideColor, packOffset(x, 0.0F), packOffset(x, maxH),
                1.0F, 0, null, 0.0F, null, 0, 496
            );
        }
        for (Object item2 : horizontalGuides) {
            float y = KotlinReflectBridge.unboxFloat(item2);
            ComposeGraphics.drawLine(
                drawScope, guideColor, packOffset(0.0F, y), packOffset(maxW, y),
                1.0F, 0, null, 0.0F, null, 0, 496
            );
        }
        return Unit.INSTANCE;
    }

    static void renderSnapGuidesCanvas(Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-147007242);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            List verticalSnapGuides = HudEditorState.INSTANCE.getVerticalSnapGuides();
            List horizontalSnapGuides = HudEditorState.INSTANCE.getHorizontalSnapGuides();
            if (verticalSnapGuides.isEmpty() && horizontalSnapGuides.isEmpty()) {
                ScopeUpdateScope scope = composer2.endRestartGroup();
                if (scope != null) {
                    scope.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContentAlternate(
                        idx, (Composer) recomposer, ((Number) rechanged).intValue()
                    ));
                }
                return;
            }
            long guideColor = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier fillMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean guidesDirty = composer2.changedInstance(verticalSnapGuides)
                | composer2.changed(guideColor)
                | composer2.changedInstance(horizontalSnapGuides);
            Function1 drawBlock = (Function1) ComposeStateUtils.remember(
                composer2,
                guidesDirty,
                () -> (Function1) drawScope ->
                    HudEditorOverlayUi.resolveItems(verticalSnapGuides, horizontalSnapGuides, guideColor, (DrawScope) drawScope)
            );
            CanvasKt.Canvas(fillMod, drawBlock, composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContent(
                idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static Unit populateGroupedLazyList(Map groupedMap, LazyListScope lazyListScope) {
        for (Entry entry : (Iterable<Entry>) groupedMap.entrySet()) {
            String key = (String) entry.getKey();
            List value = (List) entry.getValue();
            ComposeUiReflectBridge.LazyListScope_item$default(
                lazyListScope,
                "group:" + key,
                null,
                ComposableLambdaKt.composableLambdaInstance(
                    1522789980,
                    true,
                    (Function3) (lazyItemScope, composer, number) -> HudEditorOverlayUi.renderContentSecondary(
                        key, value, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                    )
                ),
                2,
                null
            );
            Function1 keyFn = hudPanelEntry -> HudEditorOverlayUi.resolveHudPanelPrimary((HudPanelEntry) hudPanelEntry);
            lazyListScope.items(
                value.size(),
                new HudEditorOverlayUi.PrimaryActionEntry(keyFn, value),
                new HudEditorOverlayUi.ActionEntry(HudEditorOverlayUi.Holder.INSTANCE, value),
                (Function4) ComposableLambdaKt.composableLambdaInstance(
                    802480018, true, new HudEditorOverlayUi.AndroidxCompose(value)
                )
            );
        }
        return Unit.INSTANCE;
    }

    static Unit renderInspectorExpandedContent(
        MutableState queryState, Map groupedMap, BoxScope boxScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier rootMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy rootColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rootColPolicy, rootMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier headerPadMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(14.0F), ComposeUnits.dp(8.0F), ComposeUnits.dp(6.0F), ComposeUnits.dp(4.0F)
            );
            short headerMask = 384;
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getCenterVertically(),
                composer,
                14 & headerMask >> 3 | 112 & headerMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, headerRowPolicy, headerPadMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "HUD Editor",
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ThemeColors.INSTANCE.onBackground(composer, 6), null, TextUnitKt.getSp(14),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24582, 0, 131048
            );
            String sideIcon = HudEditorState.INSTANCE.isGuidesVisible() ? "chevron-left" : "chevron-right";
            Object cachedMoveSide = composer.rememberedValue();
            if (cachedMoveSide == Composer.Companion.getEmpty()) {
                cachedMoveSide = (Function0) HudEditorOverlayUi::resolveTarget;
                composer.updateRememberedValue(cachedMoveSide);
            }
            NebulaUiPrimitives.renderSectionAlt(
                sideIcon, "Move panel to the other side", (Function0) cachedMoveSide, null,
                false, false, false, ComposeUnits.dp(26.0F), ComposeUnits.dp(13.0F), composer, 113246640, 120
            );
            Object cachedCollapse = composer.rememberedValue();
            if (cachedCollapse == Composer.Companion.getEmpty()) {
                cachedCollapse = (Function0) HudEditorOverlayUi::resolveTargetSecondary;
                composer.updateRememberedValue(cachedCollapse);
            }
            NebulaUiPrimitives.renderSectionAlt(
                "x", "Collapse panel", (Function0) cachedCollapse, null,
                false, false, false, ComposeUnits.dp(26.0F), ComposeUnits.dp(13.0F), composer, 113246646, 120
            );
            composer.endNode();
            String queryText = (String) queryState.getValue();
            Object cachedQueryUpdate = composer.rememberedValue();
            if (cachedQueryUpdate == Composer.Companion.getEmpty()) {
                cachedQueryUpdate = (Function1) str -> HudEditorOverlayUi.resolveUiState(queryState, (String) str);
                composer.updateRememberedValue(cachedQueryUpdate);
            }
            Modifier searchMod = ComposeLayout.paddingHVDefault(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(10.0F), 0.0F, 2
            );
            Object cachedFocusHandler = composer.rememberedValue();
            if (cachedFocusHandler == Composer.Companion.getEmpty()) {
                cachedFocusHandler = (Function1) focusState ->
                    HudEditorOverlayUi.resolveFocusState((FocusState) focusState);
                composer.updateRememberedValue(cachedFocusHandler);
            }
            SearchInputField.renderSection(
                queryText,
                (Function1) cachedQueryUpdate,
                "Search HUDs...",
                FocusChangedModifierKt.onFocusChanged(searchMod, (Function1) cachedFocusHandler),
                composer,
                432,
                0
            );
            Modifier listBoxMod = ComposeLayout.paddingLTRB(
                ComposeLayout.fillMaxWidth(
                    ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1
                ),
                0.0F, ComposeUnits.dp(6.0F), 0.0F, 0.0F, 13
            );
            MeasurePolicy listBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, listBoxPolicy, listBoxMod);
            BoxScope listBoxScope = BoxScopeInstance.INSTANCE;
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer, 0, 3);
            if (groupedMap.isEmpty()) {
                composer.startReplaceGroup(-1262501808);
                String currentQuery = (String) queryState.getValue();
                String emptyMsg = StringsKt.isBlank(currentQuery)
                    ? "No HUDs are enabled. Turn a HUD on in its module's settings to place it here."
                    : "No HUDs match \"" + currentQuery + "\".";
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    emptyMsg,
                    ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(14.0F)),
                    ThemeColors.INSTANCE.onSurface(composer, 6), null, TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24624, 0, 131048
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1262064956);
                composer.endReplaceGroup();
            }
            Modifier lazyFillMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            PaddingValues contentPadding = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(
                0.0F, 0.0F, ComposeUnits.dp(8.0F), ComposeUnits.dp(6.0F), 3, null
            );
            boolean mapChanged = composer.changedInstance(groupedMap);
            Object cachedListBuilder = composer.rememberedValue();
            Function1 listBuilder;
            if (!mapChanged && cachedListBuilder != Composer.Companion.getEmpty()) {
                listBuilder = (Function1) cachedListBuilder;
            } else {
                listBuilder = scope -> HudEditorOverlayUi.resolveLookupMap(groupedMap, (LazyListScope) scope);
                composer.updateRememberedValue(listBuilder);
            }
            LazyDslKt.LazyColumn(
                lazyFillMod, lazyListState, contentPadding, false,
                (Vertical) null, (Horizontal) null, (FlingBehavior) null, false,
                (OverscrollEffect) null, (LazyLayoutCacheWindow) null, listBuilder,
                composer, 390, 0, 1016
            );
            ThemedScrollbars.renderVerticalLazyListScrollbar(
                listBoxScope, lazyListState, null, null, 0.0F, ComposeUnits.dp(2.0F), null,
                composer, 196614, 46
            );
            composer.endNode();
            NebulaUiPrimitives.renderSection(null, composer, 0, 1);
            HudEditorToolbarUi.renderInspectorFooter(composer, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderInspectorFloatingPanel(BoxScope boxScope2, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(972355694);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(boxScope2) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Alignment alignment = HudEditorState.INSTANCE.isGuidesVisible()
                ? Alignment.Companion.getTopEnd()
                : Alignment.Companion.getTopStart();
            if (!HudEditorState.INSTANCE.isSnapEnabled()) {
                composer2.startReplaceGroup(-2105769310);
                String expandIcon = HudEditorState.INSTANCE.isGuidesVisible() ? "chevron-left" : "chevron-right";
                Modifier collapsedMod = ComposeLayout.paddingAll(
                    boxScope2.align(Modifier.Companion, alignment), ComposeUnits.dp(12.0F)
                );
                Object cachedPos = composer2.rememberedValue();
                if (cachedPos == Composer.Companion.getEmpty()) {
                    cachedPos = (Function1) coords ->
                        HudEditorOverlayUi.resolveLayoutCoordinates((LayoutCoordinates) coords);
                    composer2.updateRememberedValue(cachedPos);
                }
                Object cachedExpand = composer2.rememberedValue();
                if (cachedExpand == Composer.Companion.getEmpty()) {
                    cachedExpand = (Function0) HudEditorOverlayUi::resolveTargetPrimary;
                    composer2.updateRememberedValue(cachedExpand);
                }
                NebulaUiPrimitives.renderSection(
                    "HUDs",
                    (Function0) cachedExpand,
                    OnGloballyPositionedModifierKt.onGloballyPositioned(collapsedMod, (Function1) cachedPos),
                    expandIcon, null, false, composer2, 54, 48
                );
                composer2.endReplaceGroup();
                ScopeUpdateScope scope = composer2.endRestartGroup();
                if (scope != null) {
                    scope.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContent(
                        boxScope2, idx, (Composer) recomposer, ((Number) rechanged).intValue()
                    ));
                }
                return;
            }
            composer2.startReplaceGroup(-2105382988);
            composer2.endReplaceGroup();
            MutableState queryState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf("")
            );
            FocusManager focusManager = (FocusManager) composer2.consume(CompositionLocalsKt.getLocalFocusManager());
            Integer layoutRev = HudEditorState.INSTANCE.getLayoutRevision();
            boolean focusChanged = composer2.changedInstance(focusManager);
            Object cachedTask = composer2.rememberedValue();
            Function2 clearFocusTask;
            if (!focusChanged && cachedTask != Composer.Companion.getEmpty()) {
                clearFocusTask = (Function2) cachedTask;
            } else {
                clearFocusTask = new HudEditorOverlayUi.AsyncTask(focusManager, null);
                composer2.updateRememberedValue(clearFocusTask);
            }
            EffectsKt.LaunchedEffect(layoutRev, clearFocusTask, composer2, 0);
            Map<String, List<HudPanelEntry>> groupedMap = buildFilteredHudMap((String) queryState.getValue());
            Modifier alignedMod = ComposeLayout.fillMaxHeight(
                ComposeLayout.width(
                    ComposeLayout.paddingAll(boxScope2.align(Modifier.Companion, alignment), ComposeUnits.dp(12.0F)),
                    HudEditorOverlayUi.FACTOR
                ),
                0.0F,
                1
            );
            Object cachedPanelPos = composer2.rememberedValue();
            if (cachedPanelPos == Composer.Companion.getEmpty()) {
                cachedPanelPos = (Function1) coords ->
                    HudEditorOverlayUi.resolveLayoutCoordinatesPrimary((LayoutCoordinates) coords);
                composer2.updateRememberedValue(cachedPanelPos);
            }
            Modifier panelMod = ComposeGraphics.border(
                OnGloballyPositionedModifierKt.onGloballyPositioned(alignedMod, (Function1) cachedPanelPos),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.hudBorder(composer2, 6),
                HudEditorOverlayUi.CORNER_SHAPE
            );
            BlurContainers.frostedPanel(
                panelMod,
                ComposeUnits.dp(10.0F),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.85F),
                0.0F,
                HudEditorOverlayUi.CORNER_SHAPE,
                ComposableLambdaKt.rememberComposableLambda(
                    2060539010,
                    true,
                    (Function3) (innerBox, innerComposer, innerChanged) -> HudEditorOverlayUi.renderContentExtra(
                        queryState, groupedMap, (BoxScope) innerBox,
                        (Composer) innerComposer, ((Number) innerChanged).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                221232,
                8
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope((Function2) (recomposer, rechanged) -> HudEditorOverlayUi.renderContentPrimary(
                boxScope2, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    private static Map<String, List<HudPanelEntry>> buildFilteredHudMap(String query) {
        List<HudPanelEntry> filtered = new ArrayList<>();
        boolean blankQuery = StringsKt.isBlank(query);
        for (Object item : HudLayoutRegistry.INSTANCE.getObservableList()) {
            HudPanelEntry entry = (HudPanelEntry) item;
            if (!entry.isState()) {
                continue;
            }
            boolean matches = blankQuery
                || StringsKt.contains(entry.getPrimaryText(), query, true)
                || StringsKt.contains(entry.getSecondaryText(), query, true);
            if (matches) {
                filtered.add(entry);
            }
        }
        Iterable<HudPanelEntry> sorted = CollectionsKt.sortedWith(filtered, HudLayoutRegistry.INSTANCE.getENTRY_COMPARATOR());
        Map<String, List<HudPanelEntry>> grouped = new LinkedHashMap<>();
        for (HudPanelEntry entry : sorted) {
            grouped.computeIfAbsent(entry.getSecondaryText(), k -> new ArrayList<>()).add(entry);
        }
        return grouped;
    }
}
