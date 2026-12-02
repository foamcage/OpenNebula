package zip.nebula.client.ui.screen.settings;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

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
public final class KeybindsManagerScreen {

    public static final void processUiState(MutableState state, Key key) {
        resetUiStateItem(state, key);
    }

    public static final Unit resolveItems(List list, MutableState state, KeybindEditorState keybindEditorState, MutableState state2, MutableState state3, MutableState state4, MutableState state5) {
        KeybindsManagerScreen.BindDrag bindDrag = resolveUiStateAlternate(state);
        resetUiStateEntry(state, null);
        Key key = bindDrag != null ? bindDrag.getTarget() : null;
        Iterable iterable = list;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                KeybindEntry keybindEntry = (KeybindEntry) item;
                if (!Objects.equals(keybindEntry.getEntryId(), bindDrag != null ? bindDrag.getEntryId() : null)) {
                    continue;
                }
                obj = item;
                break;
            }
        KeybindEntry keybindEntry2 = (KeybindEntry) obj;
        if (key != null && keybindEntry2 != null) {
            processTarget(keybindEditorState, state2, state3, state4, state5, keybindEntry2, key);
        }
        return Unit.INSTANCE;
    }

    static final void renderSection(KeybindEntry keybindEntry, boolean flag, boolean flag2, Function0 action, Function1 callback, Function1 callback2, Function0 action2, Function0 action3, Composer composer2, int idx) {
        KeybindsScreenSections.renderSection(keybindEntry, flag, flag2, action, callback, callback2, action2, action3, composer2, idx);
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiStateEntry(state, null);
        return Unit.INSTANCE;
    }

    public static final void processUiStateAlt(MutableState state, ConflictInfo conflictInfo) {
        resetUiStateExtra(state, conflictInfo);
    }

    static final ConflictInfo resolveUiStatePrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (ConflictInfo) state2.getValue();
    }

    public static final Function0 resolveActionCallback(androidx.compose.runtime.State state) {
        return getActionCallbackPrimary(state);
    }

    static final LayoutCoordinates resolveLayoutCoordinates(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (LayoutCoordinates) state2.getValue();
    }

    public static final Unit resolveBinds(List list, Function2 block, Function1 callback, Function1 callback2, LazyListScope lazyListScope) {
        ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "binds", null, ComposableLambdaKt.composableLambdaInstance(1203454593, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> KeybindsManagerScreen.renderContentExtra(list, block, callback, callback2, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 2, null);
        return Unit.INSTANCE;
    }

    public static final Comparable getComparable(Key key) {
        return key.getValue();
    }

    public static final KeybindsManagerScreen.KeybindValidationError resolveUiStateSecondary(MutableState state) {
        return resolveUiStateFallback(state);
    }

    public static final Unit resolveTarget(KeybindEditorState keybindEditorState, List list) {
        Iterable iterable = list;
        for (Object item : iterable) {
            KeybindEntry keybindEntry = (KeybindEntry) item;
            keybindEditorState.clearKeybind(keybindEntry);
        }
        return Unit.INSTANCE;
    }

    static final int getCount(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).intValue();
    }

    public static final Unit resolveEnabled(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 0.4F : 1.0F);
        return Unit.INSTANCE;
    }

    public static final Offset resolveOffset(MutableState state, MutableState state2) {
        LayoutCoordinates layoutCoordinates = resolveLayoutCoordinates(state2);
        return ComposeUnits.offsetBox(layoutCoordinates != null ? ComposeUiReflectBridge.LayoutCoordinates_windowToLocal_MK_Hz9U(layoutCoordinates, ComposeUnits.offsetUnbox((Offset) state.getValue())) : ComposeUnits.offsetUnbox((Offset) state.getValue()));
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveOrderedMap(LinkedHashMap map, String str, String str2, Function1 callback, Function2 block, Function1 callback2, Function0 action, Function0 action2, LazyListScope lazyListScope) {
        Map map2 = map;
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
            String key = (String) entry.getKey();
            List value = (List) entry.getValue();
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "owner:" + key, null, ComposableLambdaKt.composableLambdaInstance(1389947070, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> KeybindsManagerScreen.renderContent(key, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 2, null);
            Function1 callback3 = keybindEntry -> KeybindsManagerScreen.resolveTarget((KeybindEntry) keybindEntry);
            Function1 callback4 = KeybindsManagerScreen.PrimaryHolder.INSTANCE;
            lazyListScope.items(value.size(), callback3 != null ? new KeybindsManagerScreen.SecondaryActionEntry(callback3, value) : null, new KeybindsManagerScreen.PrimaryActionEntry(callback4, value), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new KeybindsManagerScreen.AndroidxCompose(value, str, str2, callback, block, callback2, action, action2)))));
        }
        return Unit.INSTANCE;
    }

    static final void resetUiState(MutableState state, KeybindsManagerScreen.KeybindValidationError keybindValidationError) {
        state.setValue(keybindValidationError);
    }

    static final void resetUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    static final void resetUiStateExtra(MutableState state, ConflictInfo conflictInfo) {
        state.setValue(conflictInfo);
    }

    public static final Function0 resolveActionCallbackPrimary(androidx.compose.runtime.State state) {
        return getActionCallback(state);
    }

    public static final void processCounterState(MutableIntState intState, int idx) {
        resetCounterState(intState, idx);
    }

    static final void renderSection(List list, String str2, Function1 callback, String str3, String str4, Function1 callback2, Function2 block, Function1 callback3, Function0 action, Function0 action2, Modifier modifier, Composer composer2, int idx, int changed, int defaultFlags) {
        KeybindsScreenSections.renderSection(list, str2, callback, str3, str4, callback2, block, callback3, action, action2, modifier, composer2, idx, changed, defaultFlags);
    }

    static final Key resolveKey(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Key) state2.getValue();
    }

    public static final Unit resolveTransformCallback(Function1 callback, List list) {
        callback.invoke(list);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, LayoutCoordinates layoutCoordinates) {
        resetUiStateSecondary(state, layoutCoordinates);
        return Unit.INSTANCE;
    }

    static final Function1 getTransformCallback(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    static final int rememberUiValue(boolean flag, Composer composer, int idx) {
        boolean matched = false;
        Object remembered = ComposeStateUtils.remember(composer, () -> SnapshotIntStateKt.mutableIntStateOf(0));
        MutableIntState intState2 = (MutableIntState) remembered;
        remembered = flag;
        matched = (idx & 14 ^ 6) > 4 && composer.changed(flag) || (idx & 6) == 4;
        Object remembered2 = ComposeStateUtils.remember(composer, matched, () -> new KeybindsManagerScreen.SecondaryAsyncTask(flag, intState2, null));
        EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer, 14 & idx);
        return resolveCount(intState2);
    }

    public static final void processTarget(NavController navController, ModuleNavigationState moduleNavigationState, KeybindEntry keybindEntry) {
        processTargetPrimary(navController, moduleNavigationState, keybindEntry);
    }

    public static final Unit renderContent(KeybindEntry keybindEntry, Function1 callback, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
        renderSection(keybindEntry, callback, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void renderSection(KeybindEntry keybindEntry, Function1 callback, Function0 action, Function0 action2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1157040496);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(keybindEntry) : composer2.changedInstance(keybindEntry)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(keybindEntry);
            Object obj = composer2.rememberedValue();
            Object item2;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                ConflictInfo currentConflict = keybindEntry.getCurrentConflict();
                composer2.updateRememberedValue(currentConflict);
                item2 = currentConflict;
            }
            ConflictInfo conflictInfo = (ConflictInfo) item2;
            item2 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state2 = (MutableState) item2;
            item2 = keybindEntry.getBoundKey();
            Object remembered = ComposeStateUtils.remember(composer2, () -> new KeybindsManagerScreen.AsyncTask(state2, null));
            EffectsKt.LaunchedEffect(item2, (Function2) remembered, composer2, Keybind.STABILITY_FLAGS);
            item2 = conflictInfo;
            if (conflictInfo == null) {
                item2 = resolveUiStatePrimary(state2);
            }
            ConflictInfo conflictInfo2 = (ConflictInfo) item2;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            obj = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Vertical) obj, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            item2 = keybindEntry.getDisplayName();
            String[] strs = new String[] { keybindEntry.getCategoryName(), keybindEntry.getSubCategory() };
            Iterable iterable = CollectionsKt.listOf(strs);
            String str = (String) item2;
            Collection list = new ArrayList();
            for (Object item : iterable) {
                String text2 = (String) item;
                if (text2.length() > 0) {
                    list.add(item);
                }
            }
            SettingRowContainer.renderSection(str, KotlinStringUtils.joinToString((List) list, " \u00b7 "), null, null, ComposableLambdaKt.rememberComposableLambda(6370394, true, ((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContentAlt(keybindEntry, callback, conflictInfo2, action2, action, state2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 12);
            if (conflictInfo2 == null) {
                composer2.startReplaceGroup(-353890374);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-353890373);
                KeybindConflictBanner.renderConflictBanner(conflictInfo2, 0.0F, composer2, ConflictInfo.COMPOSE_STABILITY, 2);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContent(keybindEntry, callback, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final void processTargetPrimary(NavController navController, ModuleNavigationState moduleNavigationState, KeybindEntry keybindEntry) {
        switch ((Object) (keybindEntry)) {
           case zip.nebula.client.config.setting.KeybindEntry.SettingBind _ -> {
      ModuleBase module = ((KeybindEntry.SettingBind) keybindEntry).getDescriptor().getModule();
      if (module == null) {
                    ClientSettingsScreen.setSelectedCategoryName(((KeybindEntry.SettingBind) keybindEntry).getDescriptor().getCategoryName());
                    navController.navigate("settings");
                } else {
                    moduleNavigationState.setActiveGroup(module, ((KeybindEntry.SettingBind) keybindEntry).getDescriptor().getCategoryName());
                    ModuleNavigationState.openModuleDefault(moduleNavigationState, module, null, 2, null);
                    navController.navigate("modules");
                }
           }
           case zip.nebula.client.config.setting.KeybindEntry.CommandBind _ -> {
      navController.navigate("keybinds");
           }
           case null, default -> {
      throw new NoWhenBranchMatchedException();
           }
        }
    }

    static final void resetUiStatePrimary(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void processUiStateExtra(MutableState state, KeybindsManagerScreen.KeybindValidationError keybindValidationError) {
        resetUiState(state, keybindValidationError);
    }

    public static final Unit resolveUiState(MutableState state, MutableState state2, MutableState state3, Map map, MutableState state4, KeybindEntry keybindEntry, Offset offset) {
        resetUiStatePrimary(state2, null);
        resetUiState(state3, null);
        state.setValue(offset);
        resetUiStateEntry(state4, new KeybindsManagerScreen.BindDrag(keybindEntry.getEntryId(), keybindEntry.getDisplayName(), resolveKey(map, ComposeUnits.offsetUnbox(offset))));
        return Unit.INSTANCE;
    }

    static final void resetUiStateSecondary(MutableState state, LayoutCoordinates layoutCoordinates) {
        state.setValue(layoutCoordinates);
    }

    public static final Object resolveTarget(KeybindEntry keybindEntry) {
        return keybindEntry.getEntryId();
    }

    public static final void renderSection(Composer composer2, int idx) {
        KeybindsScreenSections.renderSection(composer2, idx);
    }

    static final void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2127353858);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            byte sizeDp = 14;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            renderSectionAlt("Bound", ComposeGraphics.colorBox(ThemeColors.INSTANCE.primary(composer2, 6)), ThemeColors.INSTANCE.primary(composer2, 6), composer2, 6);
            renderSectionAlt("Only with modifiers", ComposeGraphics.colorBox(KeyboardLayoutVisualizer.rememberUiValue(composer2, 0)), KeyboardLayoutVisualizer.rememberUiValue(composer2, 0), composer2, 6);
            renderSectionAlt("Conflict", null, KeybindConflictBanner.resolveConflictColor(HotmValidationSeverity.WARNING, composer2, 6), composer2, 54);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveDropdownSetting(DropdownSetting dropdownSetting, String str) {
        dropdownSetting.setValue(Integer.valueOf(KeyboardLayoutStandard.valueOf(str).ordinal()));
        return Unit.INSTANCE;
    }

    static final void processTarget(KeybindEditorState keybindEditorState, MutableState state, MutableState state2, MutableState state3, MutableState state4, KeybindEntry keybindEntry, Key key) {
        resetUiStatePrimary(state, null);
        ConflictInfo conflictInfo = keybindEditorState.assignKeybind(keybindEntry, new Keybind(key, KeybindDisplayFormatter.INSTANCE.getCount()).getKeybind());
        if (conflictInfo != null) {
            resetUiStateItem(state2, key);
            resetUiState(state3, new KeybindsManagerScreen.KeybindValidationError(keybindEntry.getDisplayName(), conflictInfo));
        } else {
            resetUiState(state3, null);
            resetUiStatePrimaryAlt(state4, key);
        }
    }

    public static final Unit renderContent(KeybindEntry keybindEntry, boolean flag, boolean flag2, Function0 action, Function1 callback, Function1 callback2, Function0 action2, Function0 action3, int idx, Composer composer, int changed) {
        renderSection(keybindEntry, flag, flag2, action, callback, callback2, action2, action3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final Function0 getActionCallback(androidx.compose.runtime.State state) {
        return (Function0) state.getValue();
    }

    public static final ConflictInfo resolveComposableContent(Function2 block, KeybindEntry keybindEntry, Keybind keybind) {
        return (ConflictInfo) block.invoke(keybindEntry, keybind);
    }

    static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final Key resolveKeyPrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Key) state2.getValue();
    }

    public static final Unit renderContent(String str, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Companion Companion = Modifier.Companion;
            byte sizeDp = 16;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp2 = 16;
            byte sizeDp3 = 0;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 16;
            byte sizeDp4 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            sizeDp4 = 6;
            float dpSize4 = ComposeUnits.dp((float) sizeDp4);
            NebulaUiPrimitives.renderSection(str, ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(Companion, dpSize, dpSize3, dpSize2, dpSize4), composer, 0, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void renderSection(String str, String str2, int idx, KeybindsManagerScreen.KeybindValidationError keybindValidationError, Function0 action, Composer composer2, int changed) {
        KeybindsScreenSections.renderSection(str, str2, idx, keybindValidationError, action, composer2, changed);
    }

    public static final DisposableEffectResult createDisposableEffectResult(KeybindEditorState keybindEditorState, DisposableEffectScope disposableEffectScope) {
        keybindEditorState.attachListeners();
        return new KeybindsManagerScreen.Holder(keybindEditorState);
    }

    public static final Comparable resolveComparable(Key key) {
        return key.getType().ordinal();
    }

    static final void renderSection(KeybindsManagerScreen.BindDrag bindDrag, int idx, Function0 action, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1412407187);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changedInstance(bindDrag) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = (((index & 896) == 256) ? (byte) 1 : (byte) 0);
            Object obj = composer2.rememberedValue();
            short mask = 0;
            Object item;
            if (((sizeDp) == 0) && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier = Companion;
                item = ((kotlin.jvm.functions.Function1) density -> KeybindsManagerScreen.resolveIntOffset(action, (androidx.compose.ui.unit.Density) density));
                Companion = modifier;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            Companion = ComposeGraphics.backgroundDefault(ComposeGraphics.backgroundDefault(ClipKt.clip(OffsetKt.offset(Companion, (Function1) item), NebulaUiPrimitives.getCORNER_SHAPE()), ThemeColors.INSTANCE.background(composer2, 6), null, 2), ComposeGraphics.colorWithAlpha(color, 0.12F), null, 2);
            byte sizeDp2 = 1;
            sizeDp = 0;
            Companion = ComposeGraphics.border(Companion, ComposeUnits.dp((float) sizeDp2), ComposeGraphics.colorWithAlpha(color, 0.6F), NebulaUiPrimitives.getCORNER_SHAPE());
            sizeDp2 = 10;
            sizeDp = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 6;
            sizeDp = 0;
            Modifier modifier2 = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp2));
            sizeDp = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            String name = bindDrag.getName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer2, 24576, 24576, 114666);
            if (bindDrag.getTarget() != null) {
                composer2.startReplaceGroup(-1673756571);
                Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
                Companion = Modifier.Companion;
                byte sizeDp3 = 10;
                Modifier modifier4 = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp3));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, color, composer2, 432 | Painter.$stable, 0);
                name = new Keybind(bindDrag.getTarget(), idx).getKeybind().getText();
                body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                color2 = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color, null, color2, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer2, 24576, 24576, 114666);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1673289525);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContentAlt(bindDrag, idx, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final void resetUiStateEntry(MutableState state, KeybindsManagerScreen.BindDrag bindDrag) {
        state.setValue(bindDrag);
    }

    public static final Unit resolveUiStateAlt(MutableState state, String str) {
        resetUiStateData(state, KeybindFilterMode.valueOf(str));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state, String str) {
        resetUiStateAlt(state, str);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(KeyboardLayoutStandard keyboardLayoutStandard, DropdownSetting dropdownSetting, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable entries = KeyboardLayoutStandard.getEntries();
            boolean flag = false;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
            for (Object item : entries) {
                KeyboardLayoutStandard keyboardLayoutStandard2 = (KeyboardLayoutStandard) item;
                list.add(new ChipItem(keyboardLayoutStandard2.name(), keyboardLayoutStandard2.name()));
            }
            List list2 = (List) list;
            String text2 = keyboardLayoutStandard.name();
            flag = composer.changedInstance(dropdownSetting);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function1) (str -> KeybindsManagerScreen.resolveDropdownSetting(dropdownSetting, (java.lang.String) str)));
            CustomScrollbarContainer.renderSection(list2, text2, (Function1) remembered, null, composer, 0, 8);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final KeybindFilterMode resolveAllEnum(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (KeybindFilterMode) state2.getValue();
    }

    static final Function0 getActionCallbackPrimary(androidx.compose.runtime.State state) {
        return (Function0) state.getValue();
    }

    public static final Unit renderContentAlt(Map map, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable values = map.values();
            int index = 0;
            for (Object item : values) {
                KeybindConflictSummary keybindConflictSummary = (KeybindConflictSummary) item;
                int count = keybindConflictSummary.getEntries().size();
                index += count;
            }
            NebulaUiPrimitives.renderSectionAlt(index, "bound keybind", null, composer, 48, 4);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 12;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp)), composer, 6);
            renderSectionPrimary(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, String str2, int idx, KeybindsManagerScreen.KeybindValidationError keybindValidationError, Function0 action, int index, Composer composer, int changed) {
        renderSection(str, str2, idx, keybindValidationError, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(KeybindEntry keybindEntry, Function1 callback, ConflictInfo conflictInfo2, Function0 action, Function0 action2, MutableState state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 4;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            Keybind boundKey = keybindEntry.getBoundKey();
            byte sizeDp2 = ((composer.changedInstance(keybindEntry)) ? (byte) 1 : (byte) 0);
            boolean flag = false;
            Object obj = composer.rememberedValue();
            Object item;
            if (((sizeDp2) == 0) && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                kotlin.jvm.functions.Function1 blockingConflictRef = ((kotlin.jvm.functions.Function1) objVal -> ((KeybindEntry) keybindEntry).checkConflictForKey(((Keybind) objVal)));
                composer.updateRememberedValue(blockingConflictRef);
                item = blockingConflictRef;
            }
            Function1 conflictChecker = (Function1) item;
            item = Modifier.Companion;
            sizeDp2 = 4;
            flag = false;
            Modifier modifier2 = ComposeLayout.paddingLTRB((Modifier) item, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp2), 0.0F, 11);
            item = boundKey;
            flag = composer.changed(callback);
            Object cachedValue = composer.rememberedValue();
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                item2 = ((kotlin.jvm.functions.Function1) keybind -> KeybindsManagerScreen.resolveTransformCallbackExtra(callback, (Keybind) keybind));
                item = boundKey;
                Function1 callback2 = (Function1) item2;
                composer.updateRememberedValue(callback2);
                item2 = callback2;
            }
            item2 = (Function1) item2;
            Modifier modifier3 = modifier2;
            ConflictInfo conflictInfo3 = conflictInfo2;
            Function1 callback3 = conflictChecker;
            flag = false;
            Object cachedValue2 = composer.rememberedValue();
            Object item3;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Function1 callback4 = callback3;
                Function1 callback5 = (Function1) item2;
                Keybind keybind2 = (Keybind) item;
                Function1 callback6 = conflictInfo -> KeybindsManagerScreen.resolveUiStateExtra(state, (ConflictInfo) conflictInfo);
                item = keybind2;
                item2 = callback5;
                modifier3 = modifier2;
                conflictInfo3 = conflictInfo2;
                callback3 = callback4;
                composer.updateRememberedValue(callback6);
                item3 = callback6;
            } else {
                item3 = cachedValue2;
            }
            KeybindCaptureWidget.renderSection((Keybind) item, (Function1) item2, modifier3, conflictInfo3, callback3, (Function1) item3, composer, 196992 | Keybind.STABILITY_FLAGS | ConflictInfo.COMPOSE_STABILITY << 9, 0);
            NebulaUiPrimitives.renderSectionAlt("setting", "Open in settings", action, null, false, false, false, 0.0F, 0.0F, composer, 54, 504);
            NebulaUiPrimitives.renderSectionAlt("x", "Unbind", action2, null, false, true, false, 0.0F, 0.0F, composer, 196662, 472);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void resetUiStateItem(MutableState state, Key key) {
        state.setValue(key);
    }

    public static final Unit renderContent(String str, Color color, long longVal, int idx, Composer composer, int changed) {
        renderSectionAlt(str, color, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void resetCounterState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    public static final Unit renderContent(List list, String str, Function1 callback, String str2, String str3, Function1 callback2, Function2 block, Function1 callback3, Function0 action, Function0 action2, Modifier modifier, int idx, int index, int offset, Composer composer, int changed) {
        renderSection(list, str, callback, str2, str3, callback2, block, callback3, action, action2, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), RecomposeScopeImplKt.updateChangedFlags(index), offset);
        return Unit.INSTANCE;
    }

    static final void renderSectionAlt(Key key, List list, Function2 block, Function1 callback, Function1 callback2, Function1 callback3, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        KeybindsScreenSections.renderSectionAlt(key, list, block, callback, callback2, callback3, modifier, composer2, idx, defaultFlags);
    }

    public static final Unit renderContentAlt(Key key, List list, Function2 block, Function1 callback, Function1 callback2, Function1 callback3, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(key, list, block, callback, callback2, callback3, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Function1 resolveTransformCallback(androidx.compose.runtime.State state) {
        return getTransformCallback(state);
    }

    public static final Unit resolveTransformCallbackAlt(Function1 callback, KeybindEntry keybindEntry) {
        callback.invoke(keybindEntry);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(List list, Function2 block, Function1 callback, Function1 callback2, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                KeybindEntry keybindEntry = (KeybindEntry) item;
                composer.startMovableGroup(-1696107332, keybindEntry.getEntryId());
                if (index2 > 0) {
                    composer.startReplaceGroup(-1696105565);
                    NebulaUiPrimitives.renderSectionAlt(0.0F, 0.0F, composer, 0, 3);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1039652468);
                    composer.endReplaceGroup();
                }
                KeybindEntry keybindEntry2 = keybindEntry;
                boolean flag = composer.changed(block) | composer.changedInstance(keybindEntry);
                Object obj = composer.rememberedValue();
                Object item2;
                if (!flag && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    item2 = ((kotlin.jvm.functions.Function1) keybind -> KeybindsManagerScreen.resolveComposableContent(block, keybindEntry, (Keybind) keybind));
                    keybindEntry2 = keybindEntry;
                    Function1 callback3 = (Function1) item2;
                    composer.updateRememberedValue(callback3);
                    item2 = callback3;
                }
                item2 = (Function1) item2;
                flag = composer.changed(callback) | composer.changedInstance(keybindEntry);
                Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function0) (() -> KeybindsManagerScreen.resolveTransformCallbackAlt(callback, keybindEntry)));
                remembered = (Function0) remembered;
                flag = composer.changed(callback2) | composer.changedInstance(keybindEntry);
                Object remembered2 = ComposeStateUtils.remember(composer, flag, () -> (Function0) (() -> KeybindsManagerScreen.resolveTransformCallbackPrimary(callback2, keybindEntry)));
                renderSection(keybindEntry2, (Function1) item2, (Function0) remembered, (Function0) remembered2, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void resetUiStatePrimaryAlt(MutableState state, Key key) {
        state.setValue(key);
    }

    static final void resetUiStateData(MutableState state, KeybindFilterMode keybindFilterMode) {
        state.setValue(keybindFilterMode);
    }

    public static final Unit resolveTransformCallbackExtra(Function1 callback, Keybind keybind) {
        callback.invoke(keybind);
        return Unit.INSTANCE;
    }

    static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final void renderSectionAlt(String str, Color color, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-48332203);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(color) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(longVal) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            byte sizeDp = 3;
            byte sizeDp2 = 0;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp3 = 11;
            Companion2 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp3)), roundedCornerShape), color != null ? ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(color), 0.25F) : ComposeGraphics.colorTransparent(), null, 2);
            double value = 1.5;
            BoxKt.Box(ComposeGraphics.border(Companion2, ComposeUnits.dp((float) value + 0.0F), ComposeGraphics.colorWithAlpha(longVal, color != null ? 0.6F : 1.0F), roundedCornerShape), composer2, 0);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_style, composer2, 24576 | 14 & index, 24576, 114666);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindsManagerScreen.renderContent(str, color, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final String resolveTextPrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final Key resolveKey(Map map, long longVal) {
        Iterable entries = map.entrySet();
        Collection list = new ArrayList();
        for (Object item : entries) {
            Entry entry = (Entry) item;
            if (ComposeUnits.rectContains((Rect) entry.getValue(), longVal)) {
                list.add(item);
            }
        }
        entries = (List) list;
        Iterator it = entries.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                Entry entry2 = (Entry) item2;
                Rect value = (Rect) entry2.getValue();
                float amount = value.getRight() - value.getLeft();
                value = (Rect) entry2.getValue();
                float amount2 = amount * (value.getBottom() - value.getTop());
                do {
                    Object item3 = it.next();
                    Entry entry3 = (Entry) item3;
                    Rect value2 = (Rect) entry3.getValue();
                    float amount3 = value2.getRight() - value2.getLeft();
                    value2 = (Rect) entry3.getValue();
                    float amount4 = amount3 * (value2.getBottom() - value2.getTop());
                    if (Float.compare(amount2, amount4) > 0) {
                        item2 = item3;
                        amount2 = amount4;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        Entry entry4 = (Entry) obj;
        return entry4 != null ? (Key) entry4.getKey() : null;
    }

    static final int resolveCount(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
    }

    static final KeybindsManagerScreen.BindDrag resolveUiStateAlternate(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (KeybindsManagerScreen.BindDrag) state2.getValue();
    }

    public static final Unit resolveTarget(KeybindEntry keybindEntry, KeybindEditorState keybindEditorState, MutableState state, MutableState state2, MutableState state3, MutableState state4, Key key) {
        if (keybindEntry != null) {
            processTarget(keybindEditorState, state, state2, state3, state4, keybindEntry, key);
        } else {
            resetUiState(state3, null);
            resetUiStatePrimaryAlt(state4, key);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, MutableState state2, MutableState state3, KeybindEntry keybindEntry) {
        resetUiState(state, null);
        resetUiStatePrimary(state2, Objects.equals(resolveTextPrimary(state2), keybindEntry.getEntryId()) ? null : keybindEntry.getEntryId());
        if (!keybindEntry.getBoundKey().isState()) {
            resetUiStatePrimaryAlt(state3, keybindEntry.getBoundKey().getKey());
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackPrimary(Function1 callback, KeybindEntry keybindEntry) {
        callback.invoke(keybindEntry);
        return Unit.INSTANCE;
    }

    public static final IntOffset resolveIntOffset(Function0 action, Density density) {
        long val = ComposeUnits.offsetUnbox((Offset) action.invoke());
        int idx = (int) (val >> 32);
        int index = 0;
        int index2 = MathKt.roundToInt(Float.intBitsToFloat(idx)) + 14;
        index = (int) (val & 4294967295L);
        int index3 = MathKt.roundToInt(Float.intBitsToFloat(index)) + 10;
        return ComposeUnits.intOffsetBox(ComposeUnits.intOffset((long) index2 << 32 | (long) index3 & 4294967295L));
    }

    public static final CharSequence resolveCharSequence(ConflictEntry conflictEntry) {
        return conflictEntry.getSettingName() + " (" + conflictEntry.getModuleName() + ")";
    }

    public static final Unit resolveUiStateExtra(MutableState state, ConflictInfo conflictInfo) {
        resetUiStateExtra(state, conflictInfo);
        return Unit.INSTANCE;
    }

    static final KeybindsManagerScreen.KeybindValidationError resolveUiStateFallback(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (KeybindsManagerScreen.KeybindValidationError) state2.getValue();
    }

    public static final void renderSectionPrimary(KeybindEntry keybindEntry, boolean flag, boolean flag2, Function0 action, Function1 callback, Function1 callback2, Function0 action2, Function0 action3, Composer composer, int idx) {
        renderSection(keybindEntry, flag, flag2, action, callback, callback2, action2, action3, composer, idx);
    }

    public static final Unit resolveUiStatePrimaryAlt(MutableState state, LayoutCoordinates layoutCoordinates) {
        state.setValue(layoutCoordinates);
        return Unit.INSTANCE;
    }

    static final Function1 getTransformCallbackPrimary(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    public static final Unit resolveUiStateAlt(MutableState state, Map map, MutableState state2, Offset offset) {
        state.setValue(offset);
        Key key = resolveKey(map, ComposeUnits.offsetUnbox(offset));
        KeybindsManagerScreen.BindDrag bindDrag = resolveUiStateAlternate(state2);
        if (!Objects.equals(key, bindDrag != null ? bindDrag.getTarget() : null)) {
            bindDrag = resolveUiStateAlternate(state2);
            resetUiStateEntry(state2, bindDrag != null ? KeybindsManagerScreen.BindDrag.copyWithDefaults(bindDrag, null, null, key, 3, null) : null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(KeybindsManagerScreen.BindDrag bindDrag, int idx, Function0 action, int index, Composer composer, int changed) {
        renderSection(bindDrag, idx, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Key resolveKeySecondary(MutableState state) {
        return resolveKeyPrimary(state);
    }

    public static final Function1 resolveTransformCallbackPrimary(androidx.compose.runtime.State state) {
        return getTransformCallbackPrimary(state);
    }

    public static final Unit resolveUiStateExtended(MutableState state) {
        resetUiStatePrimary(state, null);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(List list, Function2 block, Function1 callback, Function1 callback2, LazyItemScope lazyItemScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-1928758936, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> KeybindsManagerScreen.renderContentAlt(list, block, callback, callback2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class Holder implements DisposableEffectResult {

        public final KeybindEditorState clientClass;

        public Holder(KeybindEditorState clientClass2) {
            this.clientClass = clientClass2;
        }

        @Override
        public void dispose() {
            this.clientClass.detachListeners();
        }
    }

    public static final class ActionEntry implements Function1 {

        public final Function2 composableContent;

        public final KeybindEntry clientClass;

        public final void applyTimestamp(long longVal) {
            this.composableContent.invoke(this.clientClass, ComposeUnits.offsetBox(longVal));
        }

        @Override
        public Object invoke(Object obj) {
            this.applyTimestamp(ComposeUnits.offsetUnbox((Offset) obj));
            return Unit.INSTANCE;
        }

        public ActionEntry(Function2 composableContent2, KeybindEntry clientClass2) {
            this.composableContent = composableContent2;
            this.clientClass = clientClass2;
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }

        public PrimaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }
    }

    public static final class SecondaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }

        public SecondaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }
    }



    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        public AsyncTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    KeybindsManagerScreen.processUiStateAlt(this.uiState, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new KeybindsManagerScreen.AsyncTask(this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((KeybindsManagerScreen.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final MutableState uiState;

        public final androidx.compose.runtime.State stateHolder;

        public final androidx.compose.runtime.State primaryStateHolder;

        public final androidx.compose.runtime.State secondaryStateHolder;

        public final androidx.compose.runtime.State alternateStateHolder;

        public static final Unit getUiState(MutableState state, androidx.compose.runtime.State state2, Offset offset) {
            LayoutCoordinates value = (LayoutCoordinates) state.getValue();
            if (value != null) {
                LayoutCoordinates layoutCoordinates = value;
                KeybindsManagerScreen.resolveTransformCallbackPrimary(state2).invoke(ComposeUnits.offsetBox(ComposeUiReflectBridge.LayoutCoordinates_localToWindow_MK_Hz9U(layoutCoordinates, ComposeUnits.offsetUnbox(offset))));
            }
            return Unit.INSTANCE;
        }

        public static final Unit resolveStateHolder(androidx.compose.runtime.State state) {
            KeybindsManagerScreen.resolveActionCallbackPrimary(state).invoke();
            return Unit.INSTANCE;
        }

        public static final Unit resolveStateHolderPrimary(androidx.compose.runtime.State state) {
            KeybindsManagerScreen.resolveActionCallback(state).invoke();
            return Unit.INSTANCE;
        }

        public static final Unit getUiState(MutableState state, androidx.compose.runtime.State state2, PointerInputChange pointerInputChange, Offset offset) {
            pointerInputChange.consume();
            LayoutCoordinates value = (LayoutCoordinates) state.getValue();
            if (value != null) {
                LayoutCoordinates layoutCoordinates = value;
                KeybindsManagerScreen.resolveTransformCallback(state2).invoke(ComposeUnits.offsetBox(ComposeUiReflectBridge.LayoutCoordinates_localToWindow_MK_Hz9U(layoutCoordinates, ComposeInteraction.pointerPosition(pointerInputChange))));
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = DragGestureDetectorKt.detectDragGestures(pointerInputScope, ((kotlin.jvm.functions.Function1) offset -> KeybindsManagerScreen.PointerInputHandler.getUiState(this.uiState, this.stateHolder, (androidx.compose.ui.geometry.Offset) offset)), ((kotlin.jvm.functions.Function0) () -> KeybindsManagerScreen.PointerInputHandler.resolveStateHolderPrimary(this.primaryStateHolder)), ((kotlin.jvm.functions.Function0) () -> KeybindsManagerScreen.PointerInputHandler.resolveStateHolder(this.secondaryStateHolder)), ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> KeybindsManagerScreen.PointerInputHandler.getUiState(this.uiState, this.alternateStateHolder, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public PointerInputHandler(MutableState uiState2, androidx.compose.runtime.State stateHolder2, androidx.compose.runtime.State primaryStateHolder2, androidx.compose.runtime.State secondaryStateHolder2, androidx.compose.runtime.State alternateStateHolder2) {
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
            this.primaryStateHolder = primaryStateHolder2;
            this.secondaryStateHolder = secondaryStateHolder2;
            this.alternateStateHolder = alternateStateHolder2;
        }
    }

    public static final class PrimaryHolder implements Function1 {

        public static final KeybindsManagerScreen.PrimaryHolder INSTANCE = new KeybindsManagerScreen.PrimaryHolder();

        public final Void resolveVoid(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoid(obj);
        }
    }

    public static final class AssignRef extends FunctionReferenceImpl implements Function2 {

        public final ConflictInfo resolveTarget(KeybindEntry keybindEntry, Keybind keybind) {
            return ((KeybindEditorState) this.receiver).assignKeybind(keybindEntry, keybind);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveTarget((KeybindEntry) obj, (Keybind) obj2);
        }

        public AssignRef(Object obj) {
            super(2, obj, KeybindEditorState.class, "assign", "assign(Lzip/nebula/client/config/setting/KeybindEntry;Lzip/nebula/client/config/setting/Keybind;)Lzip/nebula/client/config/setting/ConflictInfo;", 0);
        }
    }

    public static final class AlternateActionEntry implements Function0 {

        public final Function1 transformCallback;

        public final KeybindEntry clientClass;

        public final void processTarget() {
            this.transformCallback.invoke(this.clientClass);
        }

        @Override
        public Object invoke() {
            this.processTarget();
            return Unit.INSTANCE;
        }

        public AlternateActionEntry(Function1 transformCallback2, KeybindEntry clientClass2) {
            this.transformCallback = transformCallback2;
            this.clientClass = clientClass2;
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (KeybindsManagerScreen.resolveKeySecondary(this.uiState) == null) {
                        return Unit.INSTANCE;
                    }
                    long val = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);
                    Continuation continuation = this;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            KeybindsManagerScreen.processUiState(this.uiState, null);
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((KeybindsManagerScreen.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public PrimaryAsyncTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new KeybindsManagerScreen.PrimaryAsyncTask(this.uiState, continuation);
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public final String text;

        public final String primaryText;

        public final Function1 transformCallback;

        public final Function2 composableContent;

        public final Function1 primaryTransformCallback;

        public final Function0 actionCallback;

        public final Function0 primaryActionCallback;

        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object obj = this.items.get(idx);
                int index2 = 14 & index;
                KeybindEntry keybindEntry = (KeybindEntry) obj;
                composer.startReplaceGroup(-1000548906);
                KeybindEntry keybindEntry2 = keybindEntry;
                boolean flag = Objects.equals(keybindEntry.getEntryId(), this.text);
                boolean matched = Objects.equals(keybindEntry.getEntryId(), this.primaryText);
                boolean matched2 = composer.changed(this.transformCallback) | ((index2 & 112 ^ 48) > 32 && composer.changedInstance(keybindEntry) || (index2 & 48) == 32);
                Object cachedValue = composer.rememberedValue();
                Object item;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item = cachedValue;
                } else {
                    boolean matched3 = matched;
                    boolean matched4 = flag;
                    Function0 alternateActionEntry = new KeybindsManagerScreen.AlternateActionEntry(this.transformCallback, keybindEntry);
                    keybindEntry2 = keybindEntry;
                    flag = matched4;
                    matched = matched3;
                    composer.updateRememberedValue(alternateActionEntry);
                    item = alternateActionEntry;
                }
                item = (Function0) item;
                matched2 = composer.changed(this.composableContent) | ((index2 & 112 ^ 48) > 32 && composer.changedInstance(keybindEntry) || (index2 & 48) == 32);
                Object remembered = ComposeStateUtils.remember(composer, matched2, () -> new KeybindsManagerScreen.ActionEntry(this.composableContent, keybindEntry));
                KeybindsManagerScreen.renderSectionPrimary(keybindEntry2, flag, matched, (Function0) item, (Function1) remembered, this.primaryTransformCallback, this.actionCallback, this.primaryActionCallback, composer, 14 & index2 >> 3);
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

        public AndroidxCompose(List items2, String text2, String primaryText2, Function1 transformCallback2, Function2 composableContent2, Function1 primaryTransformCallback2, Function0 actionCallback2, Function0 primaryActionCallback2) {
            this.items = items2;
            this.text = text2;
            this.primaryText = primaryText2;
            this.transformCallback = transformCallback2;
            this.composableContent = composableContent2;
            this.primaryTransformCallback = primaryTransformCallback2;
            this.actionCallback = actionCallback2;
            this.primaryActionCallback = primaryActionCallback2;
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public Object receiver;

        public final boolean enabled;

        public final MutableIntState counterState;

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    KeybindsManagerScreen.processCounterState(this.counterState, 0);
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    KeybindsManagerScreen.processCounterState(this.counterState, KeybindDisplayFormatter.INSTANCE.getCount());
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (this.enabled && CoroutineScopeKt.isActive(receiver2)) {
                Function1 callback = number -> KeybindsManagerScreen.SecondaryAsyncTask.resolveTimestamp(KotlinReflectBridge.unboxLong(number));
                Continuation continuation = this;
                this.receiver = receiver2;
                this.label = 1;
                if (MonotonicFrameClockKt.withFrameNanos(callback, continuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                KeybindsManagerScreen.processCounterState(this.counterState, KeybindDisplayFormatter.INSTANCE.getCount());
            }
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public SecondaryAsyncTask(boolean enabled2, MutableIntState counterState2, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled2;
            this.counterState = counterState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            KeybindsManagerScreen.SecondaryAsyncTask secondaryAsyncTask = new KeybindsManagerScreen.SecondaryAsyncTask(this.enabled, this.counterState, continuation);
            secondaryAsyncTask.receiver = obj;
            return secondaryAsyncTask;
        }

        public static final Unit resolveTimestamp(long longVal) {
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((KeybindsManagerScreen.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class OpenSettingsRef extends FunctionReferenceImpl implements Function1 {

        public final NavController clientClass;

        public final ModuleNavigationState primaryClientClass;

        @Override
        public Object invoke(Object obj) {
            this.applyTarget((KeybindEntry) obj);
            return Unit.INSTANCE;
        }

        public OpenSettingsRef(NavController clientClass2, ModuleNavigationState primaryClientClass2) {
            super(1, Kotlin.class, "openSettings", "BoundKeybindsScreen$openSettings(Lzip/nebula/client/ui/compose/NavController;Lzip/nebula/client/ui/screen/ModuleNavigationState;Lzip/nebula/client/config/setting/KeybindEntry;)V", 0);
            this.clientClass = clientClass2;
            this.primaryClientClass = primaryClientClass2;
        }

        public final void applyTarget(KeybindEntry keybindEntry) {
            KeybindsManagerScreen.processTarget(this.clientClass, this.primaryClientClass, keybindEntry);
        }
    }

    public static final class AlternateAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (KeybindsManagerScreen.resolveUiStateSecondary(this.uiState) == null) {
                        return Unit.INSTANCE;
                    }
                    long val = DurationKt.toDuration(6, DurationUnit.SECONDS);
                    Continuation continuation = this;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            KeybindsManagerScreen.processUiStateExtra(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AlternateAsyncTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new KeybindsManagerScreen.AlternateAsyncTask(this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((KeybindsManagerScreen.AlternateAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

   public final static class KeybindValidationError {
      public final String entryName;
      public final ConflictInfo conflictDetail;

      public final String getEntryName() {
         return this.entryName;
      }

      public KeybindValidationError(String entryName2, ConflictInfo conflictDetail2) {
         this.entryName = entryName2;
         this.conflictDetail = conflictDetail2;
      }

      public final ConflictInfo getConflictDetail() {
         return this.conflictDetail;
      }
   }

   public final static class BindDrag {
      public final String entryId;
      public final String name;
      public final Key target;

      public BindDrag(String entryId2, String name2, Key target2) {
         this.entryId = entryId2;
         this.name = name2;
         this.target = target2;
      }

      public final String getEntryId() {
         return this.entryId;
      }

      public final String getName() {
         return this.name;
      }

      public final Key getTarget() {
         return this.target;
      }

      public final KeybindsManagerScreen.BindDrag copy(String str, String str2, Key key) {
         return new KeybindsManagerScreen.BindDrag(str, str2, key);
      }

      public static KeybindsManagerScreen.BindDrag copyWithDefaults(KeybindsManagerScreen.BindDrag bindDrag, String str, String str2, Key key, int idx, Object obj) {
         if ((idx & 1) != 0) {
            str = bindDrag.entryId;
         }

         if ((idx & 2) != 0) {
            str2 = bindDrag.name;
         }

         if ((idx & 4) != 0) {
            key = bindDrag.target;
         }

         return bindDrag.copy(str, str2, key);
      }

      @Override
      public String toString() {
         Key target2 = this.target;
         String name2 = this.name;
         String entryId2 = this.entryId;
         return "BindDrag(entryId=" + entryId2 + ", name=" + name2 + ", target=" + target2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.entryId.hashCode();
         idx = idx * 31 + this.name.hashCode();
         return idx * 31 + (this.target == null ? 0 : this.target.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof KeybindsManagerScreen.BindDrag)) {
            return false;
         } else {
            KeybindsManagerScreen.BindDrag bindDrag = (KeybindsManagerScreen.BindDrag)other;
            if (!Objects.equals(this.entryId, bindDrag.entryId)) {
               return false;
            } else {
               return (Objects.equals(this.name, bindDrag.name)) && (Objects.equals(this.target, bindDrag.target));
            }
         }
      }
   }

}
