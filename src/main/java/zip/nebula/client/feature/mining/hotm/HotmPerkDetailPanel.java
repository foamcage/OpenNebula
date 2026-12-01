package zip.nebula.client.feature.mining.hotm;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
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
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.ZIndexModifierKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class HotmPerkDetailPanel {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1044806643);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlan) : composer2.changedInstance(hotmPlan)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(hotmSummaryCategory.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            List list = resolveItems(hotmPlan, hotmSummaryCategory);
            Iterable iterable = list;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                HotmPerkDetailPanel.TimelineEntry timelineEntry = (HotmPerkDetailPanel.TimelineEntry) item;
                list2.add(timelineEntry.getPerk().getLabel());
            }
            List list3 = (List) list2;
            long val = HotmTreePlannerView.computeTimestampAlt(hotmSummaryCategory);
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2);
            byte sizeDp = 1;
            Modifier modifier3 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            int index2 = 6 | 112 & sizeDp2 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            modifier2 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            LazyListState lazyListState2 = lazyListState;
            Object obj = null;
            boolean matched2 = false;
            Object item2 = null;
            Object item3 = null;
            Object item4 = null;
            boolean matched3 = false;
            Object item5 = null;
            Object item6 = null;
            boolean matched4 = composer2.changedInstance(list) | (index & 112) == 32 | composer2.changed(val) | composer2.changedInstance(list3) | (index & 896) == 256 | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(hotmPlan)) | composer2.changed(lazyListState);
            Object cachedValue = composer2.rememberedValue();
            Object item7;
            if (!matched4 && cachedValue != Composer.Companion.getEmpty()) {
                item7 = cachedValue;
            } else {
                Object item8 = null;
                Object item9 = null;
                boolean matched5 = false;
                Object item10 = null;
                Object item11 = null;
                Object item12 = null;
                boolean matched6 = false;
                Object item13 = null;
                Modifier modifier5 = modifier2;
                Function1 callback2 = lazyListScope -> HotmPerkDetailPanel.resolveItems(list, hotmSummaryCategory, val, list3, callback, hotmPlan, lazyListState, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier2 = modifier5;
                lazyListState2 = lazyListState;
                obj = item13;
                matched2 = matched6;
                item2 = item12;
                item3 = item11;
                item4 = item10;
                matched3 = matched5;
                item5 = item9;
                item6 = item8;
                composer2.updateRememberedValue(callback2);
                item7 = callback2;
            }
            LazyDslKt.LazyColumn(modifier2, lazyListState2, (PaddingValues) obj, matched2, (Vertical) item2, (Horizontal) item3, (FlingBehavior) item4, matched3, (OverscrollEffect) item5, (LazyLayoutCacheWindow) item6, (Function1) item7, composer2, 6, 0, 1020);
            obj = ZIndexModifierKt.zIndex(Modifier.Companion, 1.0F);
            byte sizeDp3 = 8;
            ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, (Modifier) obj, null, ComposeUnits.dp((float) sizeDp3), 0.0F, null, composer2, 24960 | 14 & index2, 52);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmPerkDetailPanel.renderContent(hotmPlan, hotmSummaryCategory, callback, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(HotmPerkDetailPanel.TimelineEntry timelineEntry, int idx, String str2, int offset, int step, long longVal, boolean flag, boolean flag2, Function1 callback, Function0 action, Function0 action2, Function0 action3, Composer composer2, int primaryChanged, int defaultFlags) {
        MutableState state = null;
        boolean matched = false;
        composer2 = composer2.startRestartGroup(-285451754);
        int index = primaryChanged;
        int index2 = defaultFlags;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer2.changed(timelineEntry) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if ((primaryChanged & 3072) == 0) {
            index |= composer2.changed(offset) ? 2048 : 1024;
        }
        if ((primaryChanged & 24576) == 0) {
            index |= composer2.changed(step) ? 16384 : 8192;
        }
        if ((primaryChanged & 196608) == 0) {
            index |= composer2.changed(longVal) ? 131072 : 65536;
        }
        if ((primaryChanged & 1572864) == 0) {
            index |= composer2.changed(flag) ? 1048576 : 524288;
        }
        if ((primaryChanged & 12582912) == 0) {
            index |= composer2.changed(flag2) ? 8388608 : 4194304;
        }
        if ((primaryChanged & 100663296) == 0) {
            index |= composer2.changedInstance(callback) ? 67108864 : 33554432;
        }
        if ((primaryChanged & 805306368) == 0) {
            index |= composer2.changedInstance(action) ? 536870912 : 268435456;
        }
        if ((defaultFlags & 6) == 0) {
            index2 = defaultFlags | (composer2.changedInstance(action2) ? 4 : 2);
        }
        if ((defaultFlags & 48) == 0) {
            index2 |= composer2.changedInstance(action3) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 19) != 18, index & 1)) {
            String key = timelineEntry.getKey();
            boolean changed = composer2.changed(key);
            int index3 = 0;
            Object obj = composer2.rememberedValue();
            Object item;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = timelineEntry.getTarget();
                item = item != null ? String.valueOf(((Number)(item)).intValue()) : null;
                if (item == null) {
                    item = "";
                }
                MutableState state2 = ComposeStateUtils.mutableStateOf(item);
                composer2.updateRememberedValue(state2);
                item = state2;
            }
            MutableState state3 = (MutableState) item;
            String key2 = timelineEntry.getKey();
            index3 = ((composer2.changed(key2)) ? 1 : 0);
            Object cachedValue = composer2.rememberedValue();
            if (((index3) == 0) && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                MutableState state4 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state4);
                item = state4;
            }
            label336: {
                state = (MutableState) item;
                Integer parsedInt = StringsKt.toIntOrNull(resolveText(state3));
                label266: if (timelineEntry.getTarget() != null) {
                    if (parsedInt != null) {
                        index3 = parsedInt;
                        if ((offset <= index3) && (index3 <= step)) {
                            break label266;
                        }
                    }
                    matched = false;
                    break label336;
                }
                matched = true;
            }
            changed = matched;
            item = timelineEntry.getTarget();
            Object isUiState = isUiState(state);
            boolean matched2 = composer2.changed(state) | composer2.changed(state3) | (index & 14) == 4;
            Object cachedValue2 = composer2.rememberedValue();
            short mask = 0;
            Object item2;
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Boolean boolVal = ((Boolean) isUiState);
                Integer intVal = (Integer) item;
                Function2 asyncTask = new HotmPerkDetailPanel.AsyncTask(timelineEntry, state, state3, null);
                item = intVal;
                isUiState = boolVal;
                composer2.updateRememberedValue(asyncTask);
                item2 = asyncTask;
            }
            EffectsKt.LaunchedEffect(item, isUiState, (Function2) item2, composer2, 0);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 60;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 14;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 16;
            Modifier modifier = ComposeLayout.paddingLTRB((Modifier) item, dpSize, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 10);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 390;
            obj = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) obj, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp2 = 28;
            byte sizeDp3 = 0;
            Modifier modifier3 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp2)), NebulaUiPrimitives.getCORNER_SHAPE()), ComposeGraphics.colorWithAlpha(longVal, 0.12F), null, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp4 = 48;
            byte sizeDp5 = 0;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, ((sizeDp5) != 0));
            int index4 = 112 & sizeDp4 << 3;
            int index5 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            HotmTreePlannerView.renderSectionAlt(String.valueOf(idx), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), longVal, TextUnitKt.getSp(12), null, ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()), 0, composer2, 3072 | 896 & index >> 9, 80);
            composer2.endNode();
            item = Modifier.Companion;
            sizeDp2 = 12;
            sizeDp3 = 0;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp3 = 1;
            sizeDp5 = 0;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            sizeDp4 = 48;
            Horizontal start = Alignment.Companion.getStart();
            measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            index4 = 112 & sizeDp4 << 3;
            index5 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            HotmTreePlannerView.renderSectionAlt(timelineEntry.getPerk().getLabelPrimary(), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(13), null, null, 1, composer2, 1575936, 48);
            item = str2;
            if (str2 == null) {
                item = "Tier " + timelineEntry.getPerk().getCount() + " \u00b7 " + (timelineEntry.getPerk().getCountFallback() == 0 ? "Free unlock" : "Token unlock");
            }
            HotmTreePlannerView.renderSectionAlt((String) item, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 1, composer2, 1575936, 48);
            composer2.endNode();
            item = Modifier.Companion;
            sizeDp2 = 12;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            if (timelineEntry.getTarget() == null) {
                composer2.startReplaceGroup(-104068101);
                NebulaUiPrimitives.renderSection("Unlock", longVal, null, composer2, 6 | 112 & index >> 12, 4);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-103945372);
                androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                sizeDp5 = 8;
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
                short mask2 = 432;
                Modifier Companion = Modifier.Companion;
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion);
                HotmTreePlannerView.renderSectionAlt("Level", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3078, 112);
                String text = resolveText(state3);
                item = Modifier.Companion;
                byte sizeDp6 = 60;
                int index6 = 0;
                item = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp6));
                index6 = ((composer2.changed(state) | composer2.changed(state3) | (index & 7168) == 2048 | (index & 57344) == 16384 | (index & 14) == 4) ? 1 : 0);
                Object cachedValue3 = composer2.rememberedValue();
                if (((index6) == 0) && cachedValue3 != Composer.Companion.getEmpty()) {
                    isUiState = cachedValue3;
                } else {
                    Modifier modifier7 = (Modifier) item;
                    final androidx.compose.runtime.MutableState captured2 = state;
                    Function1 callback2 = focusState -> HotmPerkDetailPanel.resolveCount(offset, step, timelineEntry, captured2, state3, (androidx.compose.ui.focus.FocusState) focusState);
                    item = modifier7;
                    Object callback3 = callback2;
                    composer2.updateRememberedValue(callback3);
                    isUiState = ((callback3));
                }
                Modifier modifier8 = FocusChangedModifierKt.onFocusChanged((Modifier) item, (kotlin.jvm.functions.Function1)(isUiState));
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                index6 = ComposeGraphics.textAlignCenter();
                KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(KeyboardOptions.class, "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, null, ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion), 0, null, null, null, 123, null);
                boolean matched3 = !changed;
                item = text;
                boolean matched4 = composer2.changed(state3) | (index & 7168) == 2048 | (index & 57344) == 16384 | (index & 14) == 4 | (index & 234881024) == 67108864;
                Object cachedValue4 = composer2.rememberedValue();
                if (!matched4 && cachedValue4 != Composer.Companion.getEmpty()) {
                    isUiState = cachedValue4;
                } else {
                    Function1 callback4 = str -> HotmPerkDetailPanel.formatCount(offset, step, timelineEntry, callback, state3, (java.lang.String) str);
                    item = text;
                    Object callback5 = callback4;
                    composer2.updateRememberedValue(callback5);
                    isUiState = ((callback5));
                }
                NebulaUiPrimitives.renderSection((String) item, (kotlin.jvm.functions.Function1)(isUiState), modifier8, null, null, false, matched3, body_medium_style, index6, keyboardOptions, null, null, null, null, composer2, 805306368, 0, 15416);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            item = Modifier.Companion;
            sizeDp2 = 12;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            composer2.startMovableGroup(-1527316471, composer2.joinKey(idx, flag));
            sizeDp2 = 28;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 14;
            NebulaUiPrimitives.renderSectionAlt("arrow-up", "Move up", action, null, flag, false, false, dpSize2, ComposeUnits.dp((float) sizeDp2), composer2, 113246262 | 896 & index >> 21 | 57344 & index >> 6, 104);
            composer2.endMovableGroup();
            composer2.startMovableGroup(-1527311341, composer2.joinKey(idx, flag2));
            sizeDp2 = 28;
            dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 14;
            NebulaUiPrimitives.renderSectionAlt("arrow-down", "Move down", action2, null, flag2, false, false, dpSize2, ComposeUnits.dp((float) sizeDp2), composer2, 113246262 | 896 & index2 << 6 | 57344 & index >> 9, 104);
            composer2.endMovableGroup();
            item = Modifier.Companion;
            sizeDp2 = 4;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            composer2.startMovableGroup(-1527304746, idx);
            sizeDp2 = 28;
            dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 14;
            NebulaUiPrimitives.renderSectionAlt("trash-2", "Delete", action3, null, false, true, false, dpSize2, ComposeUnits.dp((float) sizeDp2), composer2, 113442870 | 896 & index2 << 3, 88);
            composer2.endMovableGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmPerkDetailPanel.renderContent(timelineEntry, idx, str2, offset, step, longVal, flag, flag2, callback, action, action2, action3, primaryChanged, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final List resolveItems(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory) {
        Map map = new LinkedHashMap();
        List list;
        if (hotmSummaryCategory == HotmSummaryCategory.UNLOCKS) {
            Iterable unlocks = hotmPlan.getUnlocks();
            Collection list2 = new ArrayList();
            for (Object item : unlocks) {
                String str = (String) item;
                HotmPerkId hotmPerkId = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(str);
                HotmPerkDetailPanel.TimelineEntry timelineEntry;
                if (hotmPerkId != null) {
                    HotmPerkId hotmPerkId2 = hotmPerkId;
                    timelineEntry = resolveLookupMap(map, hotmSummaryCategory, hotmPerkId2, null);
                } else {
                    timelineEntry = null;
                }
                if (timelineEntry != null) {
                    HotmPerkDetailPanel.TimelineEntry timelineEntry2 = timelineEntry;
                    list2.add(timelineEntry2);
                }
            }
            list = (List) list2;
        } else {
            Iterable iterable = hotmPlan.resolveItems(hotmSummaryCategory.getHotmPowderType());
            Collection list3 = new ArrayList();
            for (Object item2 : iterable) {
                HotmMilestone hotmMilestone = (HotmMilestone) item2;
                HotmPerkId hotmPerkId3 = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(hotmMilestone.getPerkId());
                HotmPerkDetailPanel.TimelineEntry timelineEntry3;
                if (hotmPerkId3 != null) {
                    HotmPerkId hotmPerkId4 = hotmPerkId3;
                    timelineEntry3 = resolveLookupMap(map, hotmSummaryCategory, hotmPerkId4, hotmMilestone.getTargetLevel());
                } else {
                    timelineEntry3 = null;
                }
                if (timelineEntry3 != null) {
                    HotmPerkDetailPanel.TimelineEntry timelineEntry4 = timelineEntry3;
                    list3.add(timelineEntry4);
                }
            }
            list = (List) list3;
        }
        return list;
    }

    private static final boolean isItems(List list, int idx, int index) {
        return ((0 <= idx) && (idx < list.size())) && ((0 <= index) && (index < list.size())) && Math.abs(idx - index) == 1 && !Objects.equals(list.get(idx), list.get(index));
    }

    private static final List resolveItems(List list, int idx, int index) {
        if (((0 <= idx) && (idx < list.size())) && ((0 <= index) && (index < list.size())) && idx != index) {
            List list2 = CollectionsKt.toMutableList(list);
            list2.add(index, list2.remove(idx));
            return list2;
        } else {
            return list;
        }
    }

    private static final HotmPlan resolveUnknown(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, int idx, int index) {
        return hotmSummaryCategory == HotmSummaryCategory.UNLOCKS ? HotmPlan.copyWithDefaults(hotmPlan, 0, resolveItems(hotmPlan.getUnlocks(), idx, index), null, null, null, null, 61, null) : hotmPlan.resolveHotmPlan(hotmSummaryCategory.getHotmPowderType(), resolveItems(hotmPlan.resolveItems(hotmSummaryCategory.getHotmPowderType()), idx, index));
    }

    private static final HotmPlan resolveUnknownPrimary(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, int idx, int index) {
        HotmPowderType hotmPowderType = hotmSummaryCategory.getHotmPowderType();
        if (hotmPowderType == null) {
            return hotmPlan;
        } else {
            HotmPowderType hotmPowderType2 = hotmPowderType;
            List list = CollectionsKt.toMutableList(hotmPlan.resolveItems(hotmPowderType2));
            if (!(0 <= idx) || (idx >= list.size())) {
                return hotmPlan;
            } else {
                list.set(idx, HotmMilestone.copyWithDefaults((HotmMilestone) list.get(idx), null, index, 1, null));
                return hotmPlan.resolveHotmPlan(hotmPowderType2, list);
            }
        }
    }

    private static final HotmPlan resolveUnknown(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, int idx) {
        if (hotmSummaryCategory == HotmSummaryCategory.UNLOCKS) {
            Iterable unlocks = hotmPlan.getUnlocks();
            byte sizeDp = 0;
            Collection list = new ArrayList();
            int index = 0;
            for (Object item : unlocks) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                if (index2 != idx) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            return HotmPlan.copyWithDefaults(hotmPlan, sizeDp, list2, null, null, null, null, 61, null);
        } else {
            Iterable iterable = hotmPlan.resolveItems(hotmSummaryCategory.getHotmPowderType());
            HotmPowderType hotmPowderType = hotmSummaryCategory.getHotmPowderType();
            Collection list3 = new ArrayList();
            int index3 = 0;
            for (Object item2 : iterable) {
                int index4 = index3++;
                if (index4 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                if (index4 != idx) {
                    list3.add(item2);
                }
            }
            List list4 = (List) list3;
            return hotmPlan.resolveHotmPlan(hotmPowderType, list4);
        }
    }

    public static final String resolveText(HotmPerkId hotmPerkId, int idx, int offset) {
        Iterable entries = HotmPowderType.getEntries();
        Collection list = new ArrayList();
        for (Object item : entries) {
            HotmPowderType hotmPowderType = (HotmPowderType) item;
            IntRange intRange = hotmPerkId.computeIntRange(hotmPowderType);
            int index = Math.max(idx, intRange.getFirst() - 1);
            int index2 = Math.min(offset, intRange.getLast());
            String str;
            if (index >= index2) {
                str = null;
            } else {
                long val = hotmPerkId.resolveTimestampForCount(index, index2);
                if (val == 0L) {
                    str = null;
                } else {
                    Locale US = Locale.US;
                    String text = "%,d";
                    Object[] objs = new Object[] { val };
                    str = String.format(US, text, objs) + " " + hotmPowderType.getLabel() + " Powder";
                }
            }
            if (str != null) {
                String text2 = str;
                list.add(text2);
            }
        }
        CharSequence formatted = KotlinStringUtils.joinToString((List) list, " + ");
        Object obj;
        if (formatted.length() == 0) {
            if (hotmPerkId.getCountFallback() == 0) {
                obj = "Free unlock";
            } else {
                obj = hotmPerkId.getHotmPowderType();
                obj = "0 " + (obj != null ? ((HotmPowderType)(obj)).getLabel() : null) + " Powder";
            }
        } else {
            obj = formatted;
        }
        return (String) obj;
    }

    private static final void processLazyListState(LazyListState lazyListState, Function1 callback, HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, int idx, int offset) {
        int firstVisibleItemIndex = lazyListState.getFirstVisibleItemIndex();
        int index = Math.min(idx, offset);
        if ((firstVisibleItemIndex <= Math.max(idx, offset)) && (index <= firstVisibleItemIndex)) {
            lazyListState.requestScrollToItem(firstVisibleItemIndex, lazyListState.getFirstVisibleItemScrollOffset());
        }
        callback.invoke(resolveUnknown(hotmPlan, hotmSummaryCategory, idx, offset));
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void resetUiStateAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final HotmPerkDetailPanel.TimelineEntry resolveLookupMap(Map map, HotmSummaryCategory hotmSummaryCategory, HotmPerkId hotmPerkId, Integer intVal) {
        int idx = ((Number) map.getOrDefault(hotmPerkId.getLabel(), 0)).intValue();
        map.put(hotmPerkId.getLabel(), idx + 1);
        return new HotmPerkDetailPanel.TimelineEntry(hotmSummaryCategory.name() + ":" + hotmPerkId.getLabel() + ":" + idx, hotmPerkId, intVal);
    }

    public static final Object resolveCount(int idx, HotmPerkDetailPanel.TimelineEntry timelineEntry) {
        return timelineEntry.getKey();
    }

    public static final Unit resolveItems(List list, HotmSummaryCategory hotmSummaryCategory, long longVal, List list2, Function1 callback, HotmPlan hotmPlan, LazyListState lazyListState, LazyListScope lazyListScope) {
        Function2 block = (number, timelineEntry) -> HotmPerkDetailPanel.resolveCount(((java.lang.Number) number).intValue(), (HotmPerkDetailPanel.TimelineEntry) timelineEntry);
        lazyListScope.items(list.size(), block != null ? new HotmPerkDetailPanel.FallbackActionEntry(block, list) : null, new HotmPerkDetailPanel.Holder(list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new HotmPerkDetailPanel.AndroidxCompose(list, hotmSummaryCategory, list, longVal, list2, callback, hotmPlan, lazyListState)))));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(hotmPlan, hotmSummaryCategory, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveCount(int idx, int offset, HotmPerkDetailPanel.TimelineEntry timelineEntry, MutableState state, MutableState state2, FocusState focusState) {
        label23: if (!focusState.getHasFocus() && isUiState(state)) {
            Integer parsedInt = StringsKt.toIntOrNull(resolveText(state2));
            if (parsedInt != null) {
                int index = parsedInt;
                if ((idx <= index) && (index <= offset)) {
                    break label23;
                }
            }
            resetUiState(state2, String.valueOf(timelineEntry.getTarget().intValue()));
        }
        resetUiStateAlt(state, focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    public static final Unit formatCount(int idx, int offset, HotmPerkDetailPanel.TimelineEntry timelineEntry, Function1 callback, MutableState state, String str) {
      try {
        int index = 0;
        CharSequence text = str;
        Appendable sb = new StringBuilder();
        int index2 = 0;
        for (int i = text.length(); index2 < i; index2++) {
            char ch = text.charAt(index2);
            if (Character.isDigit(ch)) {
                sb.append(ch);
            }
        }
        String text2 = StringsKt.take(((StringBuilder) sb).toString(), 3);
        resetUiState(state, text2);
        Integer parsedInt = StringsKt.toIntOrNull(text2);
        if (parsedInt != null) {
            index = parsedInt;
            if (((idx <= index) && (index <= offset)) && !Objects.equals(parsedInt, timelineEntry.getTarget())) {
                callback.invoke(parsedInt);
            }
        }
        return Unit.INSTANCE;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    public static final Unit renderContent(HotmPerkDetailPanel.TimelineEntry timelineEntry, int idx, String str, int index, int offset, long longVal, boolean flag, boolean flag2, Function1 callback, Function0 action, Function0 action2, Function0 action3, int step, int cursor, Composer composer, int changed) {
        renderSection(timelineEntry, idx, str, index, offset, longVal, flag, flag2, callback, action, action2, action3, composer, RecomposeScopeImplKt.updateChangedFlags(step | 1), RecomposeScopeImplKt.updateChangedFlags(cursor));
        return Unit.INSTANCE;
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiState(state, str);
    }

    public static final void renderSectionPrimary(HotmPerkDetailPanel.TimelineEntry timelineEntry, int idx, String str, int index, int offset, long longVal, boolean flag, boolean flag2, Function1 callback, Function0 action, Function0 action2, Function0 action3, Composer composer, int changed, int defaultFlags) {
        renderSection(timelineEntry, idx, str, index, offset, longVal, flag, flag2, callback, action, action2, action3, composer, changed, defaultFlags);
    }

    public static final boolean isItemsPrimary(List list, int idx, int index) {
        return isItems(list, idx, index);
    }

    public static final HotmPlan resolveUnknownSecondary(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, int idx, int index) {
        return resolveUnknownPrimary(hotmPlan, hotmSummaryCategory, idx, index);
    }

    public static final void processLazyListStatePrimary(LazyListState lazyListState, Function1 callback, HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, int idx, int index) {
        processLazyListState(lazyListState, callback, hotmPlan, hotmSummaryCategory, idx, index);
    }

    public static final HotmPlan resolveUnknownPrimary(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, int idx) {
        return resolveUnknown(hotmPlan, hotmSummaryCategory, idx);
    }

    public static final class ActionEntry implements Function0 {

        public final int count;

        public final LazyListState lazyListState;

        public final Function1 transformCallback;

        public final HotmPlan unknown;

        public final HotmSummaryCategory uNLOCKS;

        public ActionEntry(int count2, LazyListState lazyListState2, Function1 transformCallback2, HotmPlan unknown2, HotmSummaryCategory uNLOCKS2) {
            this.count = count2;
            this.lazyListState = lazyListState2;
            this.transformCallback = transformCallback2;
            this.unknown = unknown2;
            this.uNLOCKS = uNLOCKS2;
        }

        public final void processTarget() {
            HotmPerkDetailPanel.processLazyListStatePrimary(this.lazyListState, this.transformCallback, this.unknown, this.uNLOCKS, this.count, this.count + 1);
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class PrimaryActionEntry implements Function0 {

        public final Function1 transformCallback;

        public final HotmPlan unknown;

        public final HotmSummaryCategory uNLOCKS;

        public final int count;

        public PrimaryActionEntry(Function1 transformCallback2, HotmPlan unknown2, HotmSummaryCategory uNLOCKS2, int count2) {
            this.transformCallback = transformCallback2;
            this.unknown = unknown2;
            this.uNLOCKS = uNLOCKS2;
            this.count = count2;
        }

        public final void processTarget() {
            this.transformCallback.invoke(HotmPerkDetailPanel.resolveUnknownPrimary(this.unknown, this.uNLOCKS, this.count));
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final HotmPerkDetailPanel.TimelineEntry clientClass;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        public AsyncTask(HotmPerkDetailPanel.TimelineEntry clientClass2, MutableState uiState2, MutableState primaryUiState2, Continuation continuation) {
            super(2, continuation);
            this.clientClass = clientClass2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!HotmPerkDetailPanel.isUiStatePrimary(this.uiState)) {
                        MutableState primaryUiState2 = this.primaryUiState;
                        Integer target = this.clientClass.getTarget();
                        String str = target != null ? String.valueOf(target.intValue()) : null;
                        if (str == null) {
                            str = "";
                        }
                        HotmPerkDetailPanel.processUiState(primaryUiState2, str);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new HotmPerkDetailPanel.AsyncTask(this.clientClass, this.uiState, this.primaryUiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((HotmPerkDetailPanel.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class SecondaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final HotmPlan unknown;

        public final HotmSummaryCategory uNLOCKS;

        public final int count;

        public SecondaryActionEntry(Function1 transformCallback2, HotmPlan unknown2, HotmSummaryCategory uNLOCKS2, int count2) {
            this.transformCallback = transformCallback2;
            this.unknown = unknown2;
            this.uNLOCKS = uNLOCKS2;
            this.count = count2;
        }

        public final void applyCount(int idx) {
            this.transformCallback.invoke(HotmPerkDetailPanel.resolveUnknownSecondary(this.unknown, this.uNLOCKS, this.count, idx));
        }

        @Override
        public Object invoke(Object obj) {
            this.applyCount(((Number) obj).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class AlternateActionEntry implements Function0 {

        public final int count;

        public final LazyListState lazyListState;

        public final Function1 transformCallback;

        public final HotmPlan unknown;

        public final HotmSummaryCategory uNLOCKS;

        public AlternateActionEntry(int count2, LazyListState lazyListState2, Function1 transformCallback2, HotmPlan unknown2, HotmSummaryCategory uNLOCKS2) {
            this.count = count2;
            this.lazyListState = lazyListState2;
            this.transformCallback = transformCallback2;
            this.unknown = unknown2;
            this.uNLOCKS = uNLOCKS2;
        }

        public final void processTarget() {
            HotmPerkDetailPanel.processLazyListStatePrimary(this.lazyListState, this.transformCallback, this.unknown, this.uNLOCKS, this.count, this.count - 1);
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public final HotmSummaryCategory uNLOCKS;

        public final List primaryItems;

        public final long timestamp;

        public final List secondaryItems;

        public final Function1 transformCallback;

        public final HotmPlan unknown;

        public final LazyListState lazyListState;

        public AndroidxCompose(List items2, HotmSummaryCategory uNLOCKS2, List primaryItems2, long timestamp2, List secondaryItems2, Function1 transformCallback2, HotmPlan unknown2, LazyListState lazyListState2) {
            this.items = items2;
            this.uNLOCKS = uNLOCKS2;
            this.primaryItems = primaryItems2;
            this.timestamp = timestamp2;
            this.secondaryItems = secondaryItems2;
            this.transformCallback = transformCallback2;
            this.unknown = unknown2;
            this.lazyListState = lazyListState2;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index2 = 0;
            int index3 = changed;
            if ((changed & 6) == 0) {
                index3 = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index3 |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index3 & 147) != 146, index3 & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(2039820996, index3, -1, "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)");
                }
                Object obj = this.items.get(idx);
                int index4 = 14 & index3 | 112 & index3;
                HotmPerkDetailPanel.TimelineEntry timelineEntry = (HotmPerkDetailPanel.TimelineEntry) obj;
                composer.startReplaceGroup(888422497);
                Object hotmPowderType = this.uNLOCKS.getHotmPowderType();
                IntRange intRange;
                if (hotmPowderType != null) {
                    HotmPowderType hotmPowderType2 = ((HotmPowderType) hotmPowderType);
                    HotmPerkId perk = timelineEntry.getPerk();
                    intRange = perk.computeIntRange(hotmPowderType2);
                } else {
                    intRange = null;
                }
                IntRange intRange2 = intRange;
                List list = CollectionsKt.take(this.primaryItems, idx);
                int index5 = 0;
                ListIterator listIterator = list.listIterator(list.size());
                label214: {
                    while (listIterator.hasPrevious()) {
                        Object item2 = listIterator.previous();
                        HotmPerkDetailPanel.TimelineEntry timelineEntry2 = (HotmPerkDetailPanel.TimelineEntry) item2;
                        if (timelineEntry2.getPerk() == timelineEntry.getPerk()) {
                            hotmPowderType = item2;
                            break label214;
                        }
                    }
                    hotmPowderType = null;
                }
                label226: {
                    Object timelineEntry3 = (hotmPowderType);
                    if ((HotmPerkDetailPanel.TimelineEntry)(hotmPowderType) != null) {
                        Integer target = ((HotmPerkDetailPanel.TimelineEntry) timelineEntry3).getTarget();
                        if (target != null) {
                            index2 = target;
                            break label226;
                        }
                    }
                    index2 = (intRange2 != null ? intRange2.getFirst() : 1) - 1;
                }
                int index6 = index2;
                Iterable iterable = CollectionsKt.drop(this.primaryItems, idx + 1);
                label199: {
                    for (Object item : iterable) {
                        HotmPerkDetailPanel.TimelineEntry timelineEntry4 = (HotmPerkDetailPanel.TimelineEntry) item;
                        if (timelineEntry4.getPerk() == timelineEntry.getPerk()) {
                            hotmPowderType = item;
                            break label199;
                        }
                    }
                    hotmPowderType = null;
                }
                Integer intVal = (HotmPerkDetailPanel.TimelineEntry)(hotmPowderType) != null ? ((HotmPerkDetailPanel.TimelineEntry)(hotmPowderType)).getTarget() : null;
                int index7 = index6 + 1;
                int index8 = intRange2 != null ? intRange2.getLast() : 0;
                int index9;
                if (intVal != null) {
                    index9 = intVal;
                } else {
                    Integer index = timelineEntry.getPerk().getIndex();
                    index9 = (index != null ? index : 0) + 1;
                }
                int index10 = index9 - 1;
                index5 = Math.min(index8, index10);
                byte sizeDp = 0;
                Modifier Companion = Modifier.Companion;
                Vertical top = Arrangement.INSTANCE.getTop();
                Horizontal start = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
                if (idx > 0) {
                    composer.startReplaceGroup(309559670);
                    byte sizeDp2 = 16;
                    float dpSize = ComposeUnits.dp((float) sizeDp2);
                    sizeDp2 = 16;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp2), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1006462269);
                    composer.endReplaceGroup();
                }
                HotmPerkDetailPanel.TimelineEntry timelineEntry5 = timelineEntry;
                int index11 = idx + 1;
                obj = timelineEntry.getTarget();
                if (obj != null) {
                    int index12 = ((Number) obj).intValue();
                    int index13 = index11;
                    String str = HotmPerkDetailPanel.resolveText(timelineEntry.getPerk(), index6, index12);
                    timelineEntry5 = timelineEntry;
                    index11 = index13;
                    obj = str;
                } else {
                    obj = null;
                }
                int index14 = index7;
                int index15 = index5;
                long timestamp2 = this.timestamp;
                boolean isItemsPrimary = HotmPerkDetailPanel.isItemsPrimary(this.secondaryItems, idx, idx - 1);
                boolean isItemsPrimary2 = HotmPerkDetailPanel.isItemsPrimary(this.secondaryItems, idx, idx + 1);
                boolean matched = composer.changed(this.transformCallback) | composer.changedInstance(this.unknown) | composer.changed(this.uNLOCKS.ordinal()) | ((index4 & 112 ^ 48) > 32 && composer.changed(idx) || (index4 & 48) == 32);
                Object cachedValue = composer.rememberedValue();
                Object item3;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item3 = cachedValue;
                } else {
                    boolean matched2 = isItemsPrimary2;
                    boolean matched3 = isItemsPrimary;
                    long val = timestamp2;
                    String text = (String) obj;
                    int index16 = index11;
                    HotmPerkDetailPanel.TimelineEntry timelineEntry6 = timelineEntry5;
                    Function1 secondaryActionEntry = new HotmPerkDetailPanel.SecondaryActionEntry(this.transformCallback, this.unknown, this.uNLOCKS, idx);
                    timelineEntry5 = timelineEntry6;
                    index11 = index16;
                    obj = text;
                    index14 = index7;
                    index15 = index5;
                    timestamp2 = val;
                    isItemsPrimary = matched3;
                    isItemsPrimary2 = matched2;
                    composer.updateRememberedValue(secondaryActionEntry);
                    item3 = secondaryActionEntry;
                }
                item3 = (Function1) item3;
                matched = composer.changed(this.lazyListState) | composer.changed(this.transformCallback) | composer.changedInstance(this.unknown) | composer.changed(this.uNLOCKS.ordinal()) | ((index4 & 112 ^ 48) > 32 && composer.changed(idx) || (index4 & 48) == 32);
                Object remembered = ComposeStateUtils.remember(composer, matched, () -> new HotmPerkDetailPanel.AlternateActionEntry(idx, this.lazyListState, this.transformCallback, this.unknown, this.uNLOCKS));
                remembered = (Function0) remembered;
                matched = composer.changed(this.lazyListState) | composer.changed(this.transformCallback) | composer.changedInstance(this.unknown) | composer.changed(this.uNLOCKS.ordinal()) | ((index4 & 112 ^ 48) > 32 && composer.changed(idx) || (index4 & 48) == 32);
                Object remembered2 = ComposeStateUtils.remember(composer, matched, () -> new HotmPerkDetailPanel.ActionEntry(idx, this.lazyListState, this.transformCallback, this.unknown, this.uNLOCKS));
                remembered2 = (Function0) remembered2;
                matched = composer.changed(this.transformCallback) | composer.changedInstance(this.unknown) | composer.changed(this.uNLOCKS.ordinal()) | ((index4 & 112 ^ 48) > 32 && composer.changed(idx) || (index4 & 48) == 32);
                Object remembered3 = ComposeStateUtils.remember(composer, matched, () -> new HotmPerkDetailPanel.PrimaryActionEntry(this.transformCallback, this.unknown, this.uNLOCKS, idx));
                HotmPerkDetailPanel.renderSectionPrimary(timelineEntry5, index11, (String) obj, index14, index15, timestamp2, isItemsPrimary, isItemsPrimary2, (Function1) item3, (Function0) remembered, (Function0) remembered2, (Function0) remembered3, composer, 14 & index4 >> 6, 0);
                composer.endNode();
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderSection((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class Holder implements Function1 {

        public final List items;

        public Holder(List items2) {
            this.items = items2;
        }

        public final Object getCount(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class FallbackActionEntry implements Function1 {

        public final Function2 composableContent;

        public final List items;

        public FallbackActionEntry(Function2 composableContent2, List items2) {
            this.composableContent = composableContent2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.composableContent.invoke(idx, this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

   public final static class TimelineEntry {
      public final String key;
      public final HotmPerkId perk;
      public final Integer target;

      public TimelineEntry(String key2, HotmPerkId perk2, Integer target2) {
         this.key = key2;
         this.perk = perk2;
         this.target = target2;
      }

      public final String getKey() {
         return this.key;
      }

      public final HotmPerkId getPerk() {
         return this.perk;
      }

      public final Integer getTarget() {
         return this.target;
      }

      @Override
      public String toString() {
         Integer target2 = this.target;
         HotmPerkId perk2 = this.perk;
         String key2 = this.key;
         return "TimelineEntry(key=" + key2 + ", perk=" + perk2 + ", target=" + target2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.key.hashCode();
         idx = idx * 31 + this.perk.hashCode();
         return idx * 31 + (this.target == null ? 0 : this.target.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HotmPerkDetailPanel.TimelineEntry)) {
            return false;
         } else {
            HotmPerkDetailPanel.TimelineEntry timelineEntry = (HotmPerkDetailPanel.TimelineEntry)other;
            if (!Objects.equals(this.key, timelineEntry.key)) {
               return false;
            } else {
               return !(this.perk != timelineEntry.perk) && (Objects.equals(this.target, timelineEntry.target));
            }
         }
      }
   }
}
