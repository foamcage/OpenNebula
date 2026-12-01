package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.DragGestureDetectorKt;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.OffsetKt;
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
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.Modifier.Companion;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntOffset;
import androidx.compose.ui.unit.TextUnitKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.math.MathKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.setting.ConflictEntry;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindConflictSummary;
import zip.nebula.client.config.setting.KeybindEntry;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.input.KeybindCaptureWidget;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.KeybindFilterMode;
import zip.nebula.client.ui.widget.input.KeyboardInteractionState;
import zip.nebula.client.ui.widget.input.KeyboardLayoutBuilder;
import zip.nebula.client.ui.widget.input.KeyboardLayoutStandard;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.SearchInputField;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.input.VirtualKeyCap;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.screen.core.KeyboardLayoutVisualizer;
import zip.nebula.client.ui.screen.core.LocalNavController;

/** Extracted helper routines for {@link KeybindsManagerScreen}. */
final class KeybindsScreenSections {
    private KeybindsScreenSections() {}

    static void renderSection(Composer composer2, int idx) {
        Map map = null;
        List list2 = null;
        Key key2 = null;
        composer2 = composer2.startRestartGroup(-1800779975);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item6;
            if (obj == Composer.Companion.getEmpty()) {
                KeybindEditorState keybindEditorState = new KeybindEditorState();
                composer2.updateRememberedValue(keybindEditorState);
                item6 = keybindEditorState;
            } else {
                item6 = (KeybindConflictSummary) obj;
            }
            KeybindEditorState keybindEditorState2 = (KeybindEditorState) item6;
            item6 = keybindEditorState2;
            flag = composer2.changedInstance(keybindEditorState2);
            obj = composer2.rememberedValue();
            Object item7;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item7 = (KeybindsManagerScreen.BindDrag) obj;
            } else {
                Function1 callback = disposableEffectScope -> KeybindsManagerScreen.createDisposableEffectResult(keybindEditorState2, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope);
                item6 = keybindEditorState2;
                composer2.updateRememberedValue(callback);
                item7 = callback;
            }
            EffectsKt.DisposableEffect(item6, (Function1) item7, composer2, 0);
            Object cachedValue = composer2.rememberedValue();
            int index = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf("");
                composer2.updateRememberedValue(state);
                item6 = state;
            } else {
                item6 = cachedValue;
            }
            MutableState state2 = (MutableState) item6;
            String text = StringsKt.trim(KeybindsManagerScreen.resolveText(state2)).toString();
            obj = LocalNavController.getCOMPOSITION_LOCAL();
            index = 0;
            Object item8 = composer2.consume((CompositionLocal) obj);
            NavController navController = (NavController) item8;
            CompositionLocal local_scroll_host = ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST();
            Object item9 = composer2.consume(local_scroll_host);
            obj = (ModuleNavigationState) item9;
            index = keybindEditorState2.getChangeVersion();
            List macroEntries = keybindEditorState2.getMacroEntries();
            boolean matched = composer2.changed(index) | composer2.changed(macroEntries);
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched2 = false;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item6 = cachedValue2;
            } else {
                List visibleEntries = keybindEditorState2.getVisibleEntries();
                composer2.updateRememberedValue(visibleEntries);
                item6 = visibleEntries;
            }
            List list3 = (List) item6;
            boolean changed = composer2.changed(list3);
            Object cachedValue3 = composer2.rememberedValue();
            if (!changed && cachedValue3 != Composer.Companion.getEmpty()) {
                item6 = cachedValue3;
            } else {
                matched2 = false;
                Iterable iterable = list3;
                Collection list4 = new ArrayList();
                for (Object item : iterable) {
                    KeybindEntry keybindEntry2 = (KeybindEntry) item;
                    if (!keybindEntry2.getBoundKey().isState()) {
                        list4.add(item);
                    }
                }
                iterable = (List) list4;
                Map map2 = new LinkedHashMap();
                for (Object item2 : iterable) {
                    KeybindEntry keybindEntry3 = (KeybindEntry) item2;
                    Key key3 = keybindEntry3.getBoundKey().getKey();
                    Object item10 = map2.get(key3);
                    if (item10 == null) {
                        List list5 = new ArrayList();
                        map2.put(key3, list5);
                        item6 = list5;
                    } else {
                        item6 = item10;
                    }
                    List list6 = (List) item6;
                    list6.add(item2);
                }
                Map map3 = new LinkedHashMap(MapsKt.mapCapacity(map2.size()));
                Iterable entries = map2.entrySet();
                Map map4 = map3;
                for (Object item3 : entries) {
                    Entry entry = (Entry) item3;
                    item7 = entry.getKey();
                    Entry entry2 = (Entry) item3;
                    Object item11 = item7;
                    List value = (List) entry2.getValue();
                    Iterable iterable2 = value;
                    KeybindConflictSummary keybindConflictSummary = new KeybindConflictSummary(CollectionsKt.sortedWith(iterable2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         KeybindEntry cmpKeybindEntry = (KeybindEntry)_cmpA1;
         Comparable cmpModifiers = cmpKeybindEntry.getBoundKey().getModifiers();
         cmpKeybindEntry = (KeybindEntry)_cmpB1;
         Comparable cmpComparable = cmpModifiers;
         return ComparisonsKt.compareValues(cmpComparable, cmpKeybindEntry.getBoundKey().getModifiers());
      })));
                    map4.put(item11, keybindConflictSummary);
                }
                composer2.updateRememberedValue(map4);
                item6 = map4;
            }
            Map map5 = (Map) item6;
            DropdownSetting none = ClientGeneralSettings.INSTANCE.getNone();
            Object cachedValue4 = composer2.rememberedValue();
            boolean matched3 = false;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                SelectorSettingState selectorSettingState = new SelectorSettingState(none);
                composer2.updateRememberedValue(selectorSettingState);
                item6 = selectorSettingState;
            } else {
                item6 = cachedValue4;
            }
            item8 = ((SelectorSettingState) item6).observeAsState(composer2, SelectorSettingState.COMPOSE_STABILITY);
            List entries2 = KeyboardLayoutStandard.getEntries();
            int count = KeybindsManagerScreen.getCount((androidx.compose.runtime.State) item8);
            if ((0 <= count) && (count < entries2.size())) {
                item6 = entries2.get(count);
            } else {
                matched3 = false;
                item6 = KeyboardLayoutStandard.ANSI;
            }
            item9 = (KeyboardLayoutStandard) item6;
            matched2 = composer2.changed(((Enum) item9).ordinal());
            matched3 = false;
            Object cachedValue5 = composer2.rememberedValue();
            if (!matched2 && cachedValue5 != Composer.Companion.getEmpty()) {
                item6 = cachedValue5;
            } else {
                Iterable keycapsForLayout = KeyboardLayoutBuilder.INSTANCE.getKeycapsForLayout((KeyboardLayoutStandard) item9);
                Collection set = new HashSet();
                for (Object item4 : keycapsForLayout) {
                    VirtualKeyCap virtualKeyCap = (VirtualKeyCap) item4;
                    set.add(virtualKeyCap.getKey());
                }
                HashSet set2 = (HashSet) set;
                composer2.updateRememberedValue(set2);
                item6 = set2;
            }
            HashSet set3 = (HashSet) item6;
            matched3 = composer2.changed(map5) | composer2.changed(set3);
            Object cachedValue6 = composer2.rememberedValue();
            if (!matched3 && cachedValue6 != Composer.Companion.getEmpty()) {
                item6 = cachedValue6;
            } else {
                Iterable keys = map5.keySet();
                Collection list7 = new ArrayList();
                for (Object item5 : keys) {
                    Key key4 = (Key) item5;
                    if (!set3.contains(key4)) {
                        list7.add(item5);
                    }
                }
                item6 = (List) list7;
                Function1[] callbacks = new Function1[] { ((kotlin.jvm.functions.Function1) key -> KeybindsManagerScreen.resolveComparable((com.mojang.blaze3d.platform.InputConstants.Key) key)), ((kotlin.jvm.functions.Function1) key -> KeybindsManagerScreen.getComparable((com.mojang.blaze3d.platform.InputConstants.Key) key)) };
                List list8 = CollectionsKt.sortedWith((Iterable) item6, ComparisonsKt.compareBy(callbacks));
                composer2.updateRememberedValue(list8);
                item6 = list8;
            }
            cachedValue2 = (List) item6;
            boolean matched4 = composer2.changed(map5) | composer2.changed(text);
            Object cachedValue7 = composer2.rememberedValue();
            if (!matched4 && cachedValue7 != Composer.Companion.getEmpty()) {
                item6 = cachedValue7;
            } else {
                if (text.length() == 0) {
                    item6 = null;
                } else {
                    LinkedHashMap map6 = new LinkedHashMap();
                    for (Entry entry3 : ((Iterable<java.util.Map.Entry>)(map5.entrySet()))) {
                        KeybindConflictSummary value2 = (KeybindConflictSummary) entry3.getValue();
                        Iterable entries3 = value2.getEntries();
                        boolean matched5;
                        if (entries3 instanceof Collection && ((Collection) entries3).isEmpty()) {
                            matched5 = false;
                        } else {
                            Iterator it = entries3.iterator();
                            matched5 = false;
                            while (it.hasNext()) {
                                Object item12 = it.next();
                                KeybindEntry keybindEntry4 = (KeybindEntry) item12;
                                if (keybindEntry4.matchesSearchQuery(text)) {
                                    matched5 = true;
                                    break;
                                }
                            }
                        }
                        if (matched5) {
                            map6.put(entry3.getKey(), entry3.getValue());
                        }
                    }
                    item6 = map6.keySet();
                }
                Set set4 = (Set) item6;
                composer2.updateRememberedValue(set4);
                item6 = set4;
            }
            Set set5 = (Set) item6;
            item6 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state4 = (MutableState) item6;
            item6 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            cachedValue5 = (MutableState) item6;
            Iterable iterable3 = list3;
            Iterator it2 = iterable3.iterator();
            item6 = null;
            while (it2.hasNext()) {
                Object item13 = it2.next();
                KeybindEntry keybindEntry5 = (KeybindEntry) item13;
                if (Objects.equals(keybindEntry5.getEntryId(), KeybindsManagerScreen.resolveTextPrimary((MutableState) cachedValue5))) {
                    item6 = item13;
                    break;
                }
            }
            KeybindEntry keybindEntry6 = (KeybindEntry) item6;
            Object cachedValue8 = composer2.rememberedValue();
            if (cachedValue8 == Composer.Companion.getEmpty()) {
                MutableState state6 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state6);
                item6 = state6;
            } else {
                item6 = cachedValue8;
            }
            MutableState state7 = (MutableState) item6;
            Object cachedValue9 = composer2.rememberedValue();
            int index2 = 0;
            if (cachedValue9 == Composer.Companion.getEmpty()) {
                MutableState state8 = ComposeStateUtils.mutableStateOf(ComposeUnits.offsetBox(ComposeUnits.offsetZero()));
                composer2.updateRememberedValue(state8);
                item6 = state8;
            } else {
                item6 = cachedValue9;
            }
            MutableState state9 = (MutableState) item6;
            item6 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state11 = (MutableState) item6;
            index2 = 0;
            item6 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state13 = (MutableState) item6;
            index2 = 0;
            Object cachedValue10 = composer2.rememberedValue();
            boolean matched6 = false;
            if (cachedValue10 == Composer.Companion.getEmpty()) {
                Map map7 = new LinkedHashMap();
                composer2.updateRememberedValue(map7);
                item6 = map7;
            } else {
                item6 = cachedValue10;
            }
            cachedValue8 = (Map) item6;
            item6 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state15 = (MutableState) item6;
            index2 = KeybindsManagerScreen.rememberUiValue(keybindEntry6 != null || KeybindsManagerScreen.resolveUiStateAlternate(state7) != null, composer2, 0);
            item6 = KeybindsManagerScreen.resolveKeyPrimary(state13);
            matched6 = false;
            Object cachedValue11 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue11 == Composer.Companion.getEmpty()) {
                Key key5 = (Key) item6;
                Function2 primaryAsyncTask = new KeybindsManagerScreen.PrimaryAsyncTask(state13, null);
                item6 = key5;
                composer2.updateRememberedValue(primaryAsyncTask);
                item7 = primaryAsyncTask;
            } else {
                item7 = cachedValue11;
            }
            EffectsKt.LaunchedEffect(item6, (Function2) item7, composer2, 0);
            item6 = KeybindsManagerScreen.resolveUiStateFallback(state11);
            matched6 = false;
            Object cachedValue12 = composer2.rememberedValue();
            sizeDp = 0;
            if (cachedValue12 == Composer.Companion.getEmpty()) {
                KeybindsManagerScreen.KeybindValidationError keybindValidationError = (KeybindsManagerScreen.KeybindValidationError) item6;
                Function2 alternateAsyncTask = new KeybindsManagerScreen.AlternateAsyncTask(state11, null);
                item6 = keybindValidationError;
                composer2.updateRememberedValue(alternateAsyncTask);
                item7 = alternateAsyncTask;
            } else {
                item7 = cachedValue12;
            }
            EffectsKt.LaunchedEffect(item6, (Function2) item7, composer2, ConflictInfo.COMPOSE_STABILITY);
            item6 = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            matched6 = false;
            Object cachedValue13 = composer2.rememberedValue();
            sizeDp = 0;
            if (cachedValue13 == Composer.Companion.getEmpty()) {
                Modifier modifier = (Modifier) item6;
                Function1 callback2 = layoutCoordinates -> KeybindsManagerScreen.resolveUiState(state15, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates);
                item6 = modifier;
                composer2.updateRememberedValue(callback2);
                item7 = callback2;
            } else {
                item7 = cachedValue13;
            }
            Modifier modifier2 = OnGloballyPositionedModifierKt.onGloballyPositioned((Modifier) item6, (Function1) item7);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched6 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched6);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Modifier modifier4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            final KeyboardLayoutStandard captured3 = (KeyboardLayoutStandard) item9;
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(984705968, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> KeybindsManagerScreen.renderContentAlt(map5, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-619297905, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> KeybindsManagerScreen.renderContent(captured3, none, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432, 1);
            Modifier modifier6 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            byte sizeDp3 = 0;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            Vertical top2 = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start2, top2, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            Modifier modifier8 = ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            byte sizeDp4 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top3 = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(top3, start3, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier8);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
            item6 = keybindEntry6 != null ? keybindEntry6.getDisplayName() : null;
            item7 = KeybindsManagerScreen.resolveUiStateAlternate(state7);
            String text2 = item7 != null ? ((KeybindsManagerScreen.BindDrag)(item7)).getName() : null;
            int index3 = index2;
            Object keybindValidationError2 = KeybindsManagerScreen.resolveUiStateFallback(state11);
            boolean matched7 = false;
            Object cachedValue14 = composer2.rememberedValue();
            Object item14;
            if (cachedValue14 == Composer.Companion.getEmpty()) {
                KeybindsManagerScreen.KeybindValidationError keybindValidationError3 = ((KeybindsManagerScreen.KeybindValidationError) keybindValidationError2);
                String text3 = text2;
                String text4 = (String) item6;
                final androidx.compose.runtime.MutableState captured4 = (MutableState) cachedValue5;
                Function0 action = () -> KeybindsManagerScreen.resolveUiStateExtended(captured4);
                item6 = text4;
                text2 = text3;
                index3 = index2;
                keybindValidationError2 = keybindValidationError3;
                composer2.updateRememberedValue(action);
                item14 = action;
            } else {
                item14 = (Keybind) cachedValue14;
            }
            label363: {
                KeybindsManagerScreen.renderSection((String) item6, text2, index3, ((KeybindsManagerScreen.KeybindValidationError) keybindValidationError2), (Function0) item14, composer2, 24576 | ConflictInfo.COMPOSE_STABILITY << 9);
                item6 = item9;
                map = map5;
                list2 = (List) cachedValue2;
                key2 = KeybindsManagerScreen.resolveKey(state4);
                if (keybindEntry6 != null) {
                    item14 = keybindEntry6.getBoundKey();
                    if (item14 != null) {
                        Key key6 = ((Keybind)(item14)).getKey();
                        if (key6 != null) {
                            Key key7 = key6;
                            Key key8 = key2;
                            boolean isState = keybindEntry6.getBoundKey().isState();
                            item6 = item9;
                            map = map5;
                            list2 = (List) cachedValue2;
                            key2 = key8;
                            item14 = !isState ? key7 : null;
                            break label363;
                        }
                    }
                }
                item14 = null;
            }
            KeybindsManagerScreen.BindDrag bindDrag = KeybindsManagerScreen.resolveUiStateAlternate(state7);
            Key key9 = bindDrag != null ? bindDrag.getTarget() : null;
            Object key10 = KeybindsManagerScreen.resolveKeyPrimary(state13);
            boolean matched8 = keybindEntry6 != null || KeybindsManagerScreen.resolveUiStateAlternate(state7) != null;
            Key key11 = ((Key) key10);
            Key key12 = key9;
            Key key13 = (Key) item14;
            Key key14 = key2;
            KeyboardInteractionState keyboardInteractionState = new KeyboardInteractionState(key14, key13, key12, key11, set5, matched8);
            Map map8 = (Map) cachedValue8;
            matched7 = composer2.changedInstance(keybindEntry6) | composer2.changedInstance(keybindEditorState2);
            cachedValue14 = composer2.rememberedValue();
            Object item15;
            if (!matched7 && cachedValue14 != Composer.Companion.getEmpty()) {
                item15 = cachedValue14;
            } else {
                KeyboardInteractionState keyboardInteractionState2 = keyboardInteractionState;
                List list9 = list2;
                Map map9 = map;
                KeyboardLayoutStandard keyboardLayoutStandard = (KeyboardLayoutStandard) item6;
                final androidx.compose.runtime.MutableState captured5 = (MutableState) cachedValue5;
                Function1 callback3 = key -> KeybindsManagerScreen.resolveTarget(keybindEntry6, keybindEditorState2, captured5, state13, state11, state4, (com.mojang.blaze3d.platform.InputConstants.Key) key);
                item6 = keyboardLayoutStandard;
                map = map9;
                list2 = list9;
                keyboardInteractionState = keyboardInteractionState2;
                map8 = (Map) cachedValue8;
                composer2.updateRememberedValue(callback3);
                item15 = callback3;
            }
            item15 = (Function1) item15;
            Modifier Companion = Modifier.Companion;
            byte sizeDp5 = 24;
            matched7 = false;
            float dpSize = ComposeUnits.dp((float) sizeDp5);
            sizeDp5 = 24;
            matched7 = false;
            float dpSize2 = ComposeUnits.dp((float) sizeDp5);
            sizeDp5 = 20;
            matched7 = false;
            KeyboardLayoutVisualizer.renderSection((KeyboardLayoutStandard) item6, map, list2, keyboardInteractionState, map8, (Function1) item15, ComposeLayout.paddingLTRB(Companion, dpSize, 0.0F, dpSize2, ComposeUnits.dp((float) sizeDp5), 2), composer2, 1572864 | KeyboardInteractionState.STABILITY_FLAGS << 9, 0);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            item6 = KeybindsManagerScreen.resolveKey(state4);
            Key key15 = KeybindsManagerScreen.resolveKey(state4);
            List list10;
            if (key15 != null) {
                Key key16 = key15;
                Key key17 = (Key) item6;
                item6 = (KeybindConflictSummary) map5.get(key16);
                list10 = item6 != null ? ((KeybindConflictSummary)(item6)).getEntries() : null;
                item6 = key17;
            } else {
                list10 = null;
            }
            if (list10 == null) {
                list10 = CollectionsKt.emptyList();
            }
            matched7 = composer2.changedInstance(keybindEditorState2);
            cachedValue14 = composer2.rememberedValue();
            Object item16;
            if (!matched7 && cachedValue14 != Composer.Companion.getEmpty()) {
                item16 = cachedValue14;
            } else {
                List list11 = list10;
                Key key18 = (Key) item6;
                KFunction assignRef = new KeybindsManagerScreen.AssignRef(keybindEditorState2);
                item6 = key18;
                list10 = list11;
                composer2.updateRememberedValue(assignRef);
                item16 = assignRef;
            }
            Function2 block = (Function2) item16;
            matched7 = composer2.changedInstance(keybindEditorState2);
            cachedValue14 = composer2.rememberedValue();
            if (!matched7 && cachedValue14 != Composer.Companion.getEmpty()) {
                keybindValidationError2 = cachedValue14;
            } else {
                Function2 block2 = block;
                List list12 = list10;
                Key key19 = (Key) item6;
                Object unbindRef = ((kotlin.jvm.functions.Function1) (_a0) -> { ((KeybindEditorState) (keybindEditorState2)).clearKeybind(((zip.nebula.client.config.setting.KeybindEntry) _a0)); return kotlin.Unit.INSTANCE; });
                item6 = key19;
                list10 = list12;
                block = block2;
                composer2.updateRememberedValue(unbindRef);
                keybindValidationError2 = ((unbindRef));
            }
            Object callback4 = (keybindValidationError2);
            matched7 = composer2.changedInstance(keybindEditorState2);
            cachedValue14 = composer2.rememberedValue();
            if (!matched7 && cachedValue14 != Composer.Companion.getEmpty()) {
                item14 = (Keybind) cachedValue14;
            } else {
                Function1 callback5 = ((Function1) callback4);
                Function2 block3 = block;
                List list13 = list10;
                Key key20 = (Key) item6;
                Function1 callback6 = list -> KeybindsManagerScreen.resolveTarget(keybindEditorState2, (java.util.List) list);
                item6 = key20;
                list10 = list13;
                block = block3;
                callback4 = callback5;
                composer2.updateRememberedValue(callback6);
                item14 = callback6;
            }
            Function1 callback7 = (Function1) item14;
            matched7 = composer2.changedInstance(navController) | composer2.changedInstance(obj);
            cachedValue14 = composer2.rememberedValue();
            if (!matched7 && cachedValue14 != Composer.Companion.getEmpty()) {
                item15 = cachedValue14;
            } else {
                Function1 callback8 = callback7;
                Function1 callback9 = ((Function1) callback4);
                Function2 block4 = block;
                List list14 = list10;
                Key key21 = (Key) item6;
                KFunction openSettingsRef = new KeybindsManagerScreen.OpenSettingsRef(navController, (ModuleNavigationState) obj);
                item6 = key21;
                list10 = list14;
                block = block4;
                callback4 = callback9;
                callback7 = callback8;
                composer2.updateRememberedValue(openSettingsRef);
                item15 = openSettingsRef;
            }
            KeybindsManagerScreen.renderSectionAlt((Key) item6, list10, block, ((Function1) callback4), callback7, (Function1) item15, ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer2, 0, 0);
            composer2.endNode();
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp6 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp6)), 0.0F, 1), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            List list15 = list3;
            String text5 = KeybindsManagerScreen.resolveText(state2);
            Object cachedValue15 = composer2.rememberedValue();
            Object item17;
            if (cachedValue15 == Composer.Companion.getEmpty()) {
                String text6 = text5;
                Function1 callback10 = str -> KeybindsManagerScreen.resolveUiStatePrimary(state2, (java.lang.String) str);
                list15 = list3;
                text5 = text6;
                composer2.updateRememberedValue(callback10);
                item17 = callback10;
            } else {
                item17 = cachedValue15;
            }
            Function1 callback11 = (Function1) item17;
            String text7 = KeybindsManagerScreen.resolveTextPrimary((MutableState) cachedValue5);
            KeybindsManagerScreen.BindDrag bindDrag2 = KeybindsManagerScreen.resolveUiStateAlternate(state7);
            String text8 = bindDrag2 != null ? bindDrag2.getEntryId() : null;
            cachedValue15 = composer2.rememberedValue();
            if (cachedValue15 == Composer.Companion.getEmpty()) {
                String text9 = text8;
                String text10 = text7;
                Function1 callback12 = callback11;
                String text11 = text5;
                List list16 = list15;
                final androidx.compose.runtime.MutableState captured6 = (MutableState) cachedValue5;
                Function1 callback13 = keybindEntry -> KeybindsManagerScreen.resolveUiState(state11, captured6, state4, (KeybindEntry) keybindEntry);
                list15 = list16;
                text5 = text11;
                callback11 = callback12;
                text7 = text10;
                text8 = text9;
                composer2.updateRememberedValue(callback13);
                item15 = callback13;
            } else {
                item15 = cachedValue15;
            }
            item15 = (Function1) item15;
            boolean changed2 = composer2.changedInstance(cachedValue8);
            cachedValue15 = composer2.rememberedValue();
            if (!changed2 && cachedValue15 != Composer.Companion.getEmpty()) {
                key10 = cachedValue15;
            } else {
                Function1 callback14 = (Function1) item15;
                String text12 = text8;
                String text13 = text7;
                Function1 callback15 = callback11;
                String text14 = text5;
                List list17 = list15;
                final androidx.compose.runtime.MutableState captured7 = (MutableState) cachedValue5;
                final java.util.Map captured8 = (Map) cachedValue8;
                Object block5 = (kotlin.jvm.functions.Function2) ((keybindEntry, offset) -> KeybindsManagerScreen.resolveUiState(state9, captured7, state11, captured8, state7, (KeybindEntry) keybindEntry, (androidx.compose.ui.geometry.Offset) offset));
                list15 = list17;
                text5 = text14;
                callback11 = callback15;
                text7 = text13;
                text8 = text12;
                item15 = callback14;
                composer2.updateRememberedValue(block5);
                key10 = ((block5));
            }
            Object block6 = (key10);
            boolean changed3 = composer2.changedInstance(cachedValue8);
            cachedValue15 = composer2.rememberedValue();
            Object item18;
            if (!changed3 && cachedValue15 != Composer.Companion.getEmpty()) {
                item18 = cachedValue15;
            } else {
                Function2 block7 = ((Function2) block6);
                Function1 callback16 = (Function1) item15;
                String text15 = text8;
                String text16 = text7;
                Function1 callback17 = callback11;
                String text17 = text5;
                List list18 = list15;
                final java.util.Map captured9 = (Map) cachedValue8;
                Function1 callback18 = offset -> KeybindsManagerScreen.resolveUiStateAlt(state9, captured9, state7, (androidx.compose.ui.geometry.Offset) offset);
                list15 = list18;
                text5 = text17;
                callback11 = callback17;
                text7 = text16;
                text8 = text15;
                item15 = callback16;
                block6 = block7;
                composer2.updateRememberedValue(callback18);
                item18 = callback18;
            }
            Function1 callback19 = (Function1) item18;
            boolean matched9 = composer2.changedInstance(list3) | composer2.changedInstance(keybindEditorState2);
            cachedValue15 = composer2.rememberedValue();
            Object item19;
            if (!matched9 && cachedValue15 != Composer.Companion.getEmpty()) {
                item19 = cachedValue15;
            } else {
                Function1 callback20 = callback19;
                Function2 block8 = ((Function2) block6);
                Function1 callback21 = (Function1) item15;
                String text18 = text8;
                String text19 = text7;
                Function1 callback22 = callback11;
                String text20 = text5;
                List list19 = list15;
                final androidx.compose.runtime.MutableState captured10 = (MutableState) cachedValue5;
                Function0 action2 = () -> KeybindsManagerScreen.resolveItems(list3, state7, keybindEditorState2, captured10, state13, state11, state4);
                list15 = list19;
                text5 = text20;
                callback11 = callback22;
                text7 = text19;
                text8 = text18;
                item15 = callback21;
                block6 = block8;
                callback19 = callback20;
                composer2.updateRememberedValue(action2);
                item19 = action2;
            }
            item19 = (Function0) item19;
            Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (() -> KeybindsManagerScreen.resolveUiState(state7)));
            Function0 action5 = (Function0) remembered;
            Modifier Companion3 = Modifier.Companion;
            short mask = 300;
            KeybindsManagerScreen.renderSection(list15, text5, callback11, text7, text8, (Function1) item15, ((Function2) block6), callback19, (Function0) item19, action5, ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion3, ComposeUnits.dp((float) mask)), 0.0F, 1), composer2, 805503360, 6, 0);
            composer2.endNode();
            composer2.endNode();
            KeybindsManagerScreen.BindDrag bindDrag3 = KeybindsManagerScreen.resolveUiStateAlternate(state7);
            if (bindDrag3 == null) {
                composer2.startReplaceGroup(1813449993);
                composer2.endReplaceGroup();
                item6 = null;
            } else {
                composer2.startReplaceGroup(1813449994);
                KeybindsManagerScreen.BindDrag bindDrag4 = bindDrag3;
                int index4 = index2;
                Object cachedValue16 = composer2.rememberedValue();
                Object item20;
                if (cachedValue16 == Composer.Companion.getEmpty()) {
                    Function0 action6 = () -> KeybindsManagerScreen.resolveOffset(state9, state15);
                    bindDrag4 = bindDrag3;
                    index4 = index2;
                    composer2.updateRememberedValue(action6);
                    item20 = action6;
                } else {
                    item20 = cachedValue16;
                }
                KeybindsManagerScreen.renderSection(bindDrag4, index4, (Function0) item20, composer2, 384);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(List list, String str2, Function1 callback, String str3, String str4, Function1 callback2, Function2 block, Function1 callback3, Function0 action, Function0 action2, Modifier modifier, Composer composer2, int idx, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-481861800);
        int index = idx;
        int index2 = changed;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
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
            Object obj = composer2.rememberedValue();
            Object item6;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(KeybindFilterMode.All);
                composer2.updateRememberedValue(state);
                item6 = state;
            } else {
                item6 = obj;
            }
            MutableState state2 = (MutableState) item6;
            String text = StringsKt.trim(str2).toString();
            boolean matched = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(list)) | composer2.changed(text);
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item6 = cachedValue;
            } else {
                if (text.length() == 0) {
                    item6 = list;
                } else {
                    Iterable iterable = list;
                    Collection list2 = new ArrayList();
                    for (Object item : iterable) {
                        KeybindEntry keybindEntry = (KeybindEntry) item;
                        if (keybindEntry.matchesSearchQuery(text)) {
                            list2.add(item);
                        }
                    }
                    item6 = (List) list2;
                }
                List list3 = (List) item6;
                composer2.updateRememberedValue(list3);
                item6 = list3;
            }
            List list4 = (List) item6;
            obj = KeybindsManagerScreen.resolveAllEnum(state2);
            boolean matched2 = composer2.changed(list4) | composer2.changed(((Enum) obj).ordinal());
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item6 = cachedValue2;
            } else {
                Iterable iterable2 = list4;
                KeybindFilterMode keybindFilterMode = KeybindsManagerScreen.resolveAllEnum(state2);
                Collection list5 = new ArrayList();
                for (Object item2 : iterable2) {
                    KeybindEntry keybindEntry2 = (KeybindEntry) item2;
                    if (keybindFilterMode.canHandleContext(keybindEntry2)) {
                        list5.add(item2);
                    }
                }
                iterable2 = (List) list5;
                Map map = new LinkedHashMap();
                for (Object item3 : iterable2) {
                    KeybindEntry keybindEntry3 = (KeybindEntry) item3;
                    String categoryName = keybindEntry3.getCategoryName();
                    Object item7 = map.get(categoryName);
                    if (item7 == null) {
                        List list6 = new ArrayList();
                        map.put(categoryName, list6);
                        item6 = list6;
                    } else {
                        item6 = item7;
                    }
                    List list7 = (List) item6;
                    list7.add(item3);
                }
                LinkedHashMap map2 = (LinkedHashMap) map;
                composer2.updateRememberedValue(map2);
                item6 = map2;
            }
            LinkedHashMap map3 = (LinkedHashMap) item6;
            int index3 = 14 & index2;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            cachedValue = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, (androidx.compose.ui.Alignment.Horizontal) cachedValue, composer2, 14 & index3 >> 3 | 112 & index3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer2.startReplaceGroup(1453299063);
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp2 = 16;
            byte sizeDp3 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 10;
            byte sizeDp4 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            SearchInputField.renderSection(str2, callback, "Search keybinds...", ComposeLayout.paddingLTRB(modifier3, dpSize, dpSize3, dpSize2, 0.0F, 8), composer2, 384 | 14 & index >> 3 | 112 & index >> 3, 0);
            Iterable entries = KeybindFilterMode.getEntries();
            Collection list8 = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
            for (Object item4 : entries) {
                KeybindFilterMode keybindFilterMode2 = (KeybindFilterMode) item4;
                item6 = keybindFilterMode2.name();
                String label = keybindFilterMode2.getLabel();
                Iterable iterable3 = list4;
                String text2 = label;
                String text3 = (String) item6;
                int index4;
                if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                    index4 = 0;
                } else {
                    int index5 = 0;
                    for (Object item5 : iterable3) {
                        KeybindEntry keybindEntry4 = (KeybindEntry) item5;
                        if (keybindFilterMode2.canHandleContext(keybindEntry4)) {
                            if (++index5 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    index4 = index5;
                }
                int index6 = index4;
                String text4 = text2 + " " + index6;
                list8.add(new ChipItem(text3, text4));
            }
            item6 = (List) list8;
            String text5 = KeybindsManagerScreen.resolveAllEnum(state2).name();
            Object cachedValue3 = composer2.rememberedValue();
            Object item8;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                String text6 = text5;
                List list9 = (List) item6;
                sizeDp4 = 0;
                Function1 callback4 = str -> KeybindsManagerScreen.resolveUiStateAlt(state2, (java.lang.String) str);
                item6 = list9;
                text5 = text6;
                composer2.updateRememberedValue(callback4);
                item8 = callback4;
            } else {
                item8 = cachedValue3;
            }
            item8 = (Function1) item8;
            Modifier modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp5 = 16;
            float dpSize4 = ComposeUnits.dp((float) sizeDp5);
            byte sizeDp6 = 10;
            CustomScrollbarContainer.renderSection((List) item6, text5, (Function1) item8, ComposeLayout.paddingHV(modifier4, dpSize4, ComposeUnits.dp((float) sizeDp6)), composer2, 3456, 0);
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            if (map3.isEmpty()) {
                composer2.startReplaceGroup(1453956014);
                NebulaUiPrimitives.renderSectionAlt("search", "No keybinds", text.length() == 0 ? "Nothing in this filter." : "Nothing matches \"" + text + "\".", null, null, composer2, 54, 24);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1454219328);
                composer2.endReplaceGroup();
                LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                Modifier modifier5 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
                sizeDp4 = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched3 = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
                int index7 = 6 | 112 & sizeDp4 >> 6;
                BoxScope boxScope = BoxScopeInstance.INSTANCE;
                Modifier modifier7 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp7 = 12;
                boolean matched4 = false;
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp7), 7, null);
                item6 = modifier7;
                LazyListState lazyListState2 = lazyListState;
                item8 = paddingValues;
                boolean matched5 = false;
                Object item9 = null;
                Object item10 = null;
                Object item11 = null;
                boolean matched6 = false;
                Object item12 = null;
                Object item13 = null;
                matched4 = composer2.changedInstance(map3) | (index & 7168) == 2048 | (index & 57344) == 16384 | (index & 458752) == 131072 | (index & 3670016) == 1048576 | (index & 29360128) == 8388608 | (index & 234881024) == 67108864 | (index & 1879048192) == 536870912;
                Object cachedValue4 = composer2.rememberedValue();
                Object item14;
                if (!matched4 && cachedValue4 != Composer.Companion.getEmpty()) {
                    item14 = cachedValue4;
                } else {
                    Object item15 = null;
                    Object item16 = null;
                    boolean matched7 = false;
                    Object item17 = null;
                    Object item18 = null;
                    Object item19 = null;
                    boolean matched8 = false;
                    Function1 callback5 = lazyListScope -> KeybindsManagerScreen.resolveOrderedMap(map3, str3, str4, callback2, block, callback3, action, action2, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                    item6 = modifier7;
                    lazyListState2 = lazyListState;
                    item8 = paddingValues;
                    matched5 = matched8;
                    item9 = item19;
                    item10 = item18;
                    item11 = item17;
                    matched6 = matched7;
                    item12 = item16;
                    item13 = item15;
                    composer2.updateRememberedValue(callback5);
                    item14 = callback5;
                }
                LazyDslKt.LazyColumn((Modifier) item6, lazyListState2, (PaddingValues) item8, matched5, (androidx.compose.foundation.layout.Arrangement.Vertical) item9, (androidx.compose.ui.Alignment.Horizontal) item10, (FlingBehavior) item11, matched6, (OverscrollEffect) item12, (LazyLayoutCacheWindow) item13, (Function1) item14, composer2, 390, 0, 1016);
                ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 14 & index7, 62);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContent(list, str2, callback, str3, str4, callback2, block, callback3, action, action2, captured2, idx, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(KeybindEntry keybindEntry, boolean flag, boolean flag2, Function0 action, Function1 callback, Function1 callback2, Function0 action2, Function0 action3, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(590947962);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(keybindEntry) : composer2.changedInstance(keybindEntry)) ? 4 : 2);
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
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Object cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = cachedValue;
            }
            obj = (MutableState) item;
            androidx.compose.runtime.State state3 = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 12);
            androidx.compose.runtime.State state4 = SnapshotStateKt.rememberUpdatedState(callback2, composer2, 14 & index >> 15);
            androidx.compose.runtime.State state5 = SnapshotStateKt.rememberUpdatedState(action2, composer2, 14 & index >> 18);
            cachedValue = SnapshotStateKt.rememberUpdatedState(action3, composer2, 14 & index >> 21);
            long val;
            if (flag) {
                composer2.startReplaceGroup(965336749);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.12F);
            } else if (KeybindsManagerScreen.isStateHolder(state)) {
                composer2.startReplaceGroup(965338829);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(965340293);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state6 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(965342880);
                composer2.endReplaceGroup();
                val2 = color;
            } else {
                composer2.startReplaceGroup(965343653);
                long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            androidx.compose.runtime.State state7 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = (((index & 896) == 256) ? (byte) 1 : (byte) 0);
            Object cachedValue2 = composer2.rememberedValue();
            short mask = 0;
            Object item2;
            if (((sizeDp) == 0) && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Modifier modifier = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> KeybindsManagerScreen.resolveEnabled(flag2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier;
                Function1 callback3 = (Function1) item2;
                composer2.updateRememberedValue(callback3);
                item2 = callback3;
            }
            item = ComposeGraphics.backgroundDefault(GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2), KeybindsManagerScreen.resolveTimestampSecondary(state6), null, 2);
            sizeDp = 0;
            cachedValue2 = composer2.rememberedValue();
            mask = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Modifier modifier2 = (Modifier) item;
                final androidx.compose.runtime.MutableState captured1 = (MutableState) obj;
                item2 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> KeybindsManagerScreen.resolveUiStatePrimaryAlt(captured1, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                item = modifier2;
                Function1 callback4 = (Function1) item2;
                composer2.updateRememberedValue(callback4);
                item2 = callback4;
            } else {
                item2 = cachedValue2;
            }
            item = OnGloballyPositionedModifierKt.onGloballyPositioned((Modifier) item, (Function1) item2);
            item2 = keybindEntry.getEntryId();
            sizeDp = ((composer2.changed(state3) | composer2.changed(state5) | composer2.changed(cachedValue) | composer2.changed(state4)) ? (byte) 1 : (byte) 0);
            cachedValue2 = composer2.rememberedValue();
            mask = 0;
            Object item3;
            if (((sizeDp) == 0) && cachedValue2 != Composer.Companion.getEmpty()) {
                item3 = cachedValue2;
            } else {
                String str = (String) item2;
                Modifier modifier3 = (Modifier) item;
                PointerInputEventHandler pointerInputHandler = new KeybindsManagerScreen.PointerInputHandler((MutableState) obj, state3, state5, (androidx.compose.runtime.State) cachedValue, state4);
                item = modifier3;
                item2 = str;
                composer2.updateRememberedValue(pointerInputHandler);
                item3 = pointerInputHandler;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp2 = 16;
            sizeDp = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 8;
            sizeDp = 0;
            Modifier modifier4 = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp2));
            sizeDp = 10;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 1;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            String displayName = keybindEntry.getDisplayName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val3 = KeybindsManagerScreen.resolveTimestamp(state7);
            long sp = TextUnitKt.getSp(13);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(displayName, null, val3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110570);
            if (keybindEntry.getSubCategory().length() > 0) {
                composer2.startReplaceGroup(-462231386);
                displayName = keybindEntry.getSubCategory();
                body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                val3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                sp = TextUnitKt.getSp(11);
                index2 = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(displayName, null, val3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110570);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-461913822);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            if (keybindEntry.getBoundKey().isState()) {
                composer2.startReplaceGroup(-1395108129);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                long sp2 = TextUnitKt.getSp(11);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Not bound", null, color4, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_style, composer2, 24582, 24576, 114666);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1394858672);
                item = keybindEntry.getBoundKey().getText();
                long val4;
                if (keybindEntry.getBoundKey().getModifiers() == 0) {
                    composer2.startReplaceGroup(-1014822628);
                    composer2.endReplaceGroup();
                    val4 = color;
                } else {
                    composer2.startReplaceGroup(-1014822233);
                    long val5 = KeyboardLayoutVisualizer.rememberUiValue(composer2, 0);
                    composer2.endReplaceGroup();
                    val4 = val5;
                }
                NebulaUiPrimitives.renderSection((String) item, val4, null, composer2, 0, 4);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContent(keybindEntry, flag, flag2, action, callback, callback2, action2, action3, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(Key key, List list, Function2 block, Function1 callback, Function1 callback2, Function1 callback3, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1818550688);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(key) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback2) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback3) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            int index2 = 14 & index >> 18;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            composer2.startReplaceGroup(784760419);
            if (key == null) {
                composer2.startReplaceGroup(784683104);
                NebulaUiPrimitives.renderSectionAlt("keyboard", "Pick a key", "Click a key to see and edit everything bound to it.", null, null, composer2, 438, 24);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(784906056);
                composer2.endReplaceGroup();
                String text = new Keybind(key).getText();
                Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp = 6;
                androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
                androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
                ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
                Modifier modifier5 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp2 = 24;
                byte sizeDp3 = 0;
                float dpSize = ComposeUnits.dp((float) sizeDp2);
                sizeDp3 = 24;
                byte sizeDp4 = 0;
                float dpSize2 = ComposeUnits.dp((float) sizeDp3);
                sizeDp4 = 16;
                byte sizeDp5 = 0;
                float dpSize3 = ComposeUnits.dp((float) sizeDp4);
                sizeDp5 = 12;
                short mask = 0;
                float dpSize4 = ComposeUnits.dp((float) sizeDp5);
                Modifier modifier6 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier5, dpSize, dpSize3, dpSize2, dpSize4);
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                sizeDp2 = 12;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
                Horizontal horizontal = horizontalOrVertical;
                mask = 432;
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                byte sizeDp6 = 0;
                Modifier modifier8 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                byte sizeDp7 = 2;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
                byte sizeDp8 = 48;
                androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp8 >> 3 | 112 & sizeDp8 >> 3);
                boolean matched = false;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier8);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
                long sp = TextUnitKt.getSp(15);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 0, 131050);
                String str = switch(list.size()) {
                    case 0 ->
                        "Nothing bound";
                    case 1 ->
                        "1 bind";
                    default ->
                        list.size() + " binds";
                };
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                long sp2 = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050);
                composer2.endNode();
                ButtonStyleVariant Danger = ButtonStyleVariant.Danger;
                boolean matched2 = !list.isEmpty();
                String text2 = "Unbind all";
                boolean matched3 = (index & 57344) == 16384 | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(list));
                Object obj = composer2.rememberedValue();
                Object item;
                if (!matched3 && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    String text3 = "Unbind all";
                    item = ((kotlin.jvm.functions.Function0) () -> KeybindsManagerScreen.resolveTransformCallback(callback2, list));
                    text2 = text3;
                    Function0 action = (Function0) item;
                    composer2.updateRememberedValue(action);
                    item = action;
                }
                NebulaUiPrimitives.renderSection(text2, (Function0) item, null, "eraser", Danger, matched2, composer2, 27654, 4);
                composer2.endNode();
                if (list.isEmpty()) {
                    composer2.startReplaceGroup(1541743638);
                    NebulaUiPrimitives.renderSectionAlt("keyboard", "Nothing on " + text, "Drag a keybind from the list onto it, or pick one in the list and then click the key.", ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), null, composer2, 390, 16);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1542105191);
                    LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                    modifier5 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
                    sizeDp4 = 0;
                    Alignment topStart2 = Alignment.Companion.getTopStart();
                    boolean matched4 = false;
                    MeasurePolicy measurePolicy5 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched4);
                    ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier5);
                    int index3 = 6 | 112 & sizeDp4 >> 6;
                    BoxScope boxScope = BoxScopeInstance.INSTANCE;
                    Modifier modifier11 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                    sizeDp6 = 24;
                    float dpSize5 = ComposeUnits.dp((float) sizeDp6);
                    sizeDp6 = 24;
                    float dpSize6 = ComposeUnits.dp((float) sizeDp6);
                    sizeDp6 = 24;
                    PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(dpSize5, 0.0F, dpSize6, ComposeUnits.dp((float) sizeDp6), 2, null);
                    Modifier modifier12 = modifier11;
                    item = lazyListState;
                    PaddingValues paddingValues2 = paddingValues;
                    boolean matched5 = false;
                    Object item2 = null;
                    Object item3 = null;
                    Object item4 = null;
                    boolean matched6 = false;
                    Object item5 = null;
                    Object item6 = null;
                    boolean matched7 = ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(list)) | (index & 896) == 256 | (index & 7168) == 2048 | (index & 458752) == 131072;
                    Object cachedValue = composer2.rememberedValue();
                    Object item7;
                    if (!matched7 && cachedValue != Composer.Companion.getEmpty()) {
                        item7 = cachedValue;
                    } else {
                        Object item8 = null;
                        measurePolicy4 = null;
                        boolean matched8 = false;
                        Object item9 = null;
                        Object item10 = null;
                        Object item11 = null;
                        matched = false;
                        Function1 callback4 = lazyListScope -> KeybindsManagerScreen.resolveBinds(list, block, callback, callback3, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                        modifier12 = modifier11;
                        item = lazyListState;
                        paddingValues2 = paddingValues;
                        matched5 = matched;
                        item2 = item11;
                        item3 = item10;
                        item4 = item9;
                        matched6 = matched8;
                        item5 = measurePolicy4;
                        item6 = item8;
                        composer2.updateRememberedValue(callback4);
                        item7 = callback4;
                    }
                    LazyDslKt.LazyColumn(modifier12, (LazyListState) item, paddingValues2, matched5, (androidx.compose.foundation.layout.Arrangement.Vertical) item2, (androidx.compose.ui.Alignment.Horizontal) item3, (FlingBehavior) item4, matched6, (OverscrollEffect) item5, (LazyLayoutCacheWindow) item6, (Function1) item7, composer2, 390, 0, 1016);
                    ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 14 & index3, 62);
                    composer2.endNode();
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured11 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContentAlt(key, list, block, callback, callback2, callback3, captured11, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, String str2, int idx, KeybindsManagerScreen.KeybindValidationError keybindValidationError, Function0 action, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(363730597);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(str) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= ((changed & 4096) == 0 ? composer2.changed(keybindValidationError) : composer2.changedInstance(keybindValidationError)) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            String text = idx != 0 ? " to " + KeybindDisplayFormatter.INSTANCE.resolveText(idx, "...") : "";
            Triple triple;
            if (str2 != null) {
                composer2.startReplaceGroup(1652764655);
                composer2.endReplaceGroup();
                triple = new Triple("keyboard", ComposeGraphics.colorBox(color), "Drop on a key to bind " + str2 + text + ".");
            } else if (str != null) {
                composer2.startReplaceGroup(1652768236);
                composer2.endReplaceGroup();
                triple = new Triple("keyboard", ComposeGraphics.colorBox(color), idx != 0 ? "Click a key to bind " + str + text + "." : "Click a key to bind " + str + ". Hold Ctrl, Alt or Shift to bind a combination.");
            } else if (keybindValidationError != null) {
                composer2.startReplaceGroup(-303465494);
                Iterable entries = keybindValidationError.getConflictDetail().getEntries();
                CharSequence text2 = ", ";
                Object cachedValue = composer2.rememberedValue();
                Object item;
                if (cachedValue == Composer.Companion.getEmpty()) {
                    Object item2 = null;
                    byte sizeDp = 0;
                    Object item3 = null;
                    Object item4 = null;
                    CharSequence text3 = text2;
                    Iterable iterable = entries;
                    Function1 callback = conflictEntry -> KeybindsManagerScreen.resolveCharSequence((ConflictEntry) conflictEntry);
                    entries = iterable;
                    text2 = text3;
                    composer2.updateRememberedValue(callback);
                    item = callback;
                } else {
                    item = cachedValue;
                }
                String formatted = KotlinStringUtils.joinToString(entries, text2, (Function1) item);
                Triple triple2 = new Triple("circle-x", ComposeGraphics.colorBox(KeybindConflictBanner.resolveConflictColor(HotmValidationSeverity.BLOCKED, composer2, 6)), keybindValidationError.getEntryName() + " wasn't bound: macro keybind conflict with " + formatted + ".");
                composer2.endReplaceGroup();
                triple = triple2;
            } else {
                composer2.startReplaceGroup(1652788003);
                Triple triple3 = new Triple("info", ComposeGraphics.colorBox(ThemeColors.INSTANCE.onSurface(composer2, 6)), "Click a key to see its binds. Drag a keybind from the list onto a key to bind it.");
                composer2.endReplaceGroup();
                triple = triple3;
            }
            Triple triple4 = triple;
            String text4 = (String) triple4.component1();
            long val = ComposeGraphics.colorUnbox((Color) triple4.component2());
            String text5 = (String) triple4.component3();
            androidx.compose.runtime.State state = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 52;
            byte sizeDp3 = 0;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 24;
            sizeDp3 = 0;
            Modifier modifier3 = ComposeLayout.paddingHVDefault(modifier2, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            sizeDp3 = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter painter = ComposeImageResources.rememberIconPainter(text4, composer2, 0);
            long val2 = KeybindsManagerScreen.resolveTimestampPrimary(state);
            Modifier Companion = Modifier.Companion;
            byte sizeDp4 = 13;
            int index2 = 0;
            Modifier modifier5 = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp4));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, val2, composer2, 432 | Painter.$stable, 0);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            val2 = KeybindsManagerScreen.resolveTimestampPrimary(state);
            long sp = TextUnitKt.getSp(12);
            index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text5, modifier6, val2, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer2, 24576, 24960, 110568);
            if (str != null && str2 == null) {
                composer2.startReplaceGroup(-1345368885);
                ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
                NebulaUiPrimitives.renderSection("Cancel", action, null, null, Ghost, false, composer2, 24582 | 112 & index >> 9, 44);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1345276319);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContent(str, str2, idx, keybindValidationError, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
