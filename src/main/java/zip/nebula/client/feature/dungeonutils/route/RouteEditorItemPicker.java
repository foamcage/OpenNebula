package zip.nebula.client.feature.dungeonutils.route;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.FocusInteractionKt;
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
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextRangeKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.TextFieldValue;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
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
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class RouteEditorItemPicker {

    public static final float factor;

    public static final float secondaryFactor;

    public static final float altFactor;

    public static final float fallbackFactor;

    public static final Unit renderPanel(boolean flag, int idx, Composer composer, int changed) {
        renderPanel(flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final boolean canHandleUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final boolean canHandleUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Unit renderContent(int idx, List list, FocusManager focusManager, Function1 callback, int offset, ScrollState scrollState, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 8;
            byte sizeDp2 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text = idx == Integer.MAX_VALUE ? list.size() + " items" : list.size() + " / " + idx + " items";
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F);
            long sp = TextUnitKt.getSp(12);
            Modifier Companion = Modifier.Companion;
            byte sizeDp3 = 4;
            Modifier modifier3 = ComposeLayout.paddingLTRB(Companion, ComposeUnits.dp((float) sizeDp3), 0.0F, 0.0F, 0.0F, 14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier3, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24624, 0, 131048);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
            boolean matched = !list.isEmpty();
            boolean matched2 = composer.changedInstance(focusManager) | composer.changed(callback);
            Object remembered = ComposeStateUtils.remember(composer, matched2, () -> (Function0) (() -> RouteEditorItemPicker.resolveFocusManager(focusManager, callback)));
            renderPanelAlt(matched, (Function0) remembered, composer, 0);
            composer.endNode();
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp4 = 8;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp4))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.02F), null, 2);
            byte sizeDp5 = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp5);
            long color2 = ThemeColors.INSTANCE.divider(composer, 6);
            byte sizeDp6 = 8;
            modifier = ComposeGraphics.border(Companion, dpSize, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp6)));
            sizeDp2 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            int index = 112 & sizeDp2 << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier);
            if (!list.isEmpty()) {
                composer.startReplaceGroup(-1956706299);
                renderPanelExtra(list, offset, scrollState, callback, composer, 0);
                renderPanel(false, composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1956449712);
                composer.endReplaceGroup();
            }
            List list2 = list;
            int index3 = idx;
            int index4 = offset;
            boolean isEmpty = list.isEmpty();
            boolean matched3 = composer.changed(callback) | composer.changed(idx);
            Object remembered0 = composer.rememberedValue();
            Object item;
            if (!matched3 && remembered0 != Composer.Companion.getEmpty()) {
                item = remembered0;
            } else {
                boolean matched4 = isEmpty;
                Function1 callback2 = str -> RouteEditorItemPicker.resolveHandlerSecondary(callback, idx, (java.lang.String) str);
                list2 = list;
                index3 = idx;
                index4 = offset;
                isEmpty = matched4;
                composer.updateRememberedValue(callback2);
                item = callback2;
            }
            renderPanelExtra(list2, index3, index4, isEmpty, (Function1) item, composer, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveCallback(Function0 action, MutableState state) {
        if (canHandleUiStateSecondary(state)) {
            updateUiStateAltAlt(state, false);
            action.invoke();
        } else {
            updateUiStateAltAlt(state, true);
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final void updateUiState(MutableState state, String str) {
        state.setValue(str);
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveFocusManager(FocusManager focusManager, Function1 callback) {
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
        callback.invoke(((kotlin.jvm.functions.Function1) list -> RouteEditorItemPicker.resolveItems((java.util.List) list)));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(List list, int idx, ScrollState scrollState, Function1 callback, int index, Composer composer, int changed) {
        renderPanelExtra(list, idx, scrollState, callback, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    private static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveUiState(MutableState state, androidx.compose.runtime.State state2, androidx.compose.runtime.State state3, FocusState focusState) {
        if (!focusState.isFocused() && !Objects.equals(resolveTextField(state).getText(), resolveTextAlt(state2))) {
            resolveHandler(state3).invoke(resolveTextField(state).getText());
        }
        return Unit.INSTANCE;
    }

    private static final void renderPanel(List list, int idx, int offset, Function1 callback, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-508660210);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(offset) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            boolean flag = false;
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            flag = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(list.size()));
            MutableState state2 = (MutableState) remembered;
            remembered = list.size();
            flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | composer2.changed(scrollState);
            Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> new RouteEditorItemPicker.AltAsyncTask(list, scrollState, state2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 0);
            RouteDropdownMenu.renderPanel(null, ComposableLambdaKt.rememberComposableLambda(1837499272, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RouteEditorItemPicker.renderContent(idx, list, focusManager, callback, offset, scrollState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanelAlt(list, idx, offset, callback, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanel(boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderPanelAlt(flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveSnakeMessage(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(resolveFactor(state));
        return Unit.INSTANCE;
    }

    private static final void renderPanel(boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1178362227);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier Companion = Modifier.Companion;
            float amount;
            if (flag) {
                amount = altFactor;
            } else {
                byte sizeDp = 0;
                amount = ComposeUnits.dp((float) sizeDp);
            }
            Companion = ComposeLayout.fillMaxWidth(ComposeLayout.paddingLTRB(Companion, amount, 0.0F, 0.0F, 0.0F, 14), 0.0F, 1);
            byte sizeDp2 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp2)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanel(flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanel(List list, int idx, int index, boolean flag, Function1 callback, int offset, Composer composer, int changed) {
        renderPanelExtra(list, idx, index, flag, callback, composer, RecomposeScopeImplKt.updateChangedFlags(offset | 1));
        return Unit.INSTANCE;
    }

    private static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final boolean canHandleSnakeMessageAlt(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final boolean canHandleSnakeMessageFallback(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final void updateUiStateAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit resolveHandler(Function1 callback, int idx, String str) {
        callback.invoke(((kotlin.jvm.functions.Function1) list -> RouteEditorItemPicker.resolveItemsAlt(idx, str, (java.util.List) list)));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(androidx.compose.runtime.State state, MutableState state2, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = String.valueOf(resolveItemsAlt(state).size());
            boolean flag = !resolveItemsAlt(state).isEmpty();
            CharSequence formatted = KotlinStringUtils.joinToString(resolveItemsAlt(state), ", ");
            Object obj;
            if (formatted.length() == 0) {
                boolean matched = flag;
                String text = str;
                String text2 = "Empty";
                str = text;
                flag = matched;
                obj = text2;
            } else {
                obj = formatted;
            }
            obj = (String) obj;
            boolean isEmpty = resolveItemsAlt(state).isEmpty();
            boolean matched2 = canHandleUiState(state2);
            Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (() -> RouteEditorItemPicker.resolveUiState(state2)));
            RouteDropdownMenu.renderPanelAlt(str, flag, (String) obj, isEmpty, matched2, (Function0) remembered, 0.0F, composer, 196608, 64);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandlerSecondary(Function1 callback, int idx, String str) {
        callback.invoke(((kotlin.jvm.functions.Function1) list -> RouteEditorItemPicker.extractItems(idx, str, (java.util.List) list)));
        return Unit.INSTANCE;
    }

    private static final Function1 resolveHandler(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final void updateUiStateSecondary(MutableState state, boolean flag) {
        updateUiStateAltAlt(state, flag);
    }

    public static final void updateUiStateExtra(MutableState state, int idx) {
        updateUiStateSecondaryAlt(state, idx);
    }

    private static final void updateFocusRequester(FocusRequester focusRequester, MutableState state) {
        updateUiStateEntry(state, ComposeTextUnitReflectBridge.TextFieldValue_copy_3r_uNRQ$default(resolveTextField(state), null, TextRangeKt.TextRange(resolveTextField(state).getText().length()), null, 5, null));
        ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(focusRequester, 0, 1, null);
    }

    public static final List resolveItems(List list) {
        return CollectionsKt.emptyList();
    }

    public static final void updateFocusRequesterSecondary(FocusRequester focusRequester, MutableState state) {
        updateFocusRequester(focusRequester, state);
    }

    private static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveEnabled(boolean flag, Function1 callback, String str, MutableState state) {
        if (flag) {
            callback.invoke(str);
            updateUiState(state, "");
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(boolean flag, int idx, MutableState state, Function2 block, Composer composer, int changed) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changedInstance(block) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment centerStart = Alignment.Companion.getCenterStart();
            byte sizeDp = 54;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            if (resolveText(state).length() == 0) {
                composer.startReplaceGroup(1768220078);
                String str = flag ? "List is full (" + idx + " items)" : "Add an item...";
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F);
                long sp = TextUnitKt.getSp(13);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1768550383);
                composer.endReplaceGroup();
            }
            block.invoke(composer, 14 & index);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveFocusManager(FocusManager focusManager, Function1 callback, int idx, int index) {
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
        callback.invoke(((kotlin.jvm.functions.Function1) list -> RouteEditorItemPicker.resolveItems(idx, index, (java.util.List) list)));
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntry(StringListSettingState stringListSettingState, Function1 callback) {
        stringListSettingState.updateValue(callback.invoke(stringListSettingState.getSetting().getValue()));
        return Unit.INSTANCE;
    }

    private static final void renderPanelExtra(List list, int idx, ScrollState scrollState, Function1 callback, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-612129711);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(scrollState) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            boolean flag = false;
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            Modifier modifier = ComposeLayout.heightIn(Modifier.Companion, 0.0F, fallbackFactor, 1);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index2 = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.verticalScroll(RouteDropdownMenu.renderPanel(Modifier.Companion, scrollState, composer2, 6 | 112 & index >> 3), scrollState, false, null, false, 14);
            float amount;
            if (scrollState.getMaxValue() > 0) {
                byte sizeDp2 = 10;
                amount = ComposeUnits.dp((float) sizeDp2);
            } else {
                byte sizeDp3 = 0;
                amount = ComposeUnits.dp((float) sizeDp3);
            }
            Modifier modifier4 = ComposeLayout.paddingLTRB(modifier3, 0.0F, 0.0F, amount, 0.0F, 11);
            byte sizeDp4 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            Composer composer5 = composer2;
            composer2.startReplaceGroup(-1900114938);
            Iterable iterable = list;
            int index3 = 0;
            for (Object item : iterable) {
                int index4 = index3++;
                if (index4 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String text = (String) item;
                composer5.startMovableGroup(856948674, index4);
                if (index4 > 0) {
                    composer5.startReplaceGroup(856948519);
                    renderPanel(true, composer5, 6);
                    composer5.endReplaceGroup();
                } else {
                    composer5.startReplaceGroup(795623379);
                    composer5.endReplaceGroup();
                }
                int index5 = index4 + 1;
                String text2 = text;
                int index6 = idx;
                boolean matched = index4 > 0;
                boolean matched2 = index4 < CollectionsKt.getLastIndex(list);
                boolean matched3 = (index & 7168) == 2048 | composer2.changed(index4);
                Object cachedValue = composer5.rememberedValue();
                Object item2;
                if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    boolean matched4 = matched2;
                    boolean matched5 = matched;
                    int index7 = index5;
                    Function1 callback2 = str -> RouteEditorItemPicker.resolveHandler(callback, index4, (java.lang.String) str);
                    index5 = index7;
                    text2 = text;
                    index6 = idx;
                    matched = matched5;
                    matched2 = matched4;
                    composer5.updateRememberedValue(callback2);
                    item2 = callback2;
                }
                item2 = (Function1) item2;
                matched3 = composer2.changedInstance(focusManager) | (index & 7168) == 2048 | composer2.changed(index4);
                Object remembered = ComposeStateUtils.remember(composer5, matched3, () -> (Function1) (number -> RouteEditorItemPicker.resolveFocusManager(focusManager, callback, index4, KotlinReflectBridge.unboxInt(number))));
                remembered = (Function1) remembered;
                matched3 = composer2.changedInstance(focusManager) | (index & 7168) == 2048 | composer2.changed(index4);
                Object remembered2 = ComposeStateUtils.remember(composer5, matched3, () -> (Function0) (() -> RouteEditorItemPicker.resolveFocusManager(focusManager, callback, index4)));
                renderPanel(index5, text2, index6, matched, matched2, (Function1) item2, (Function1) remembered, (Function0) remembered2, composer5, 896 & index << 3);
                composer5.endMovableGroup();
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            byte sizeDp5 = 2;
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp((float) sizeDp5), composer2, 196608 | 14 & index2 | 112 & index >> 3, 14);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanel(list, idx, scrollState, callback, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void updateUiStateAltAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit resolveCount(int idx, MutableState state, String str) {
        if (str.length() <= idx) {
            updateUiState(state, str);
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderPanelAlt(List list, int idx, int index, Function1 callback, int offset, Composer composer, int changed) {
        renderPanel(list, idx, index, callback, composer, RecomposeScopeImplKt.updateChangedFlags(offset | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        updateUiStateAlt(state, !canHandleUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveCountAlt(int idx, MutableState state, TextFieldValue textFieldValue) {
        if (textFieldValue.getText().length() <= idx) {
            updateUiStateEntry(state, textFieldValue);
        }
        return Unit.INSTANCE;
    }

    public static final boolean canHandleUiStateAlt(MutableState state) {
        return canHandleUiStateSecondary(state);
    }

    private static final List resolveItemsAlt(androidx.compose.runtime.State state) {
        return (List) state.getValue();
    }

    private static final String resolveTextAlt(androidx.compose.runtime.State state) {
        return (String) state.getValue();
    }

    public static final Unit resolveFocusManager(FocusManager focusManager, Function1 callback, int idx) {
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
        callback.invoke(((kotlin.jvm.functions.Function1) list -> RouteEditorItemPicker.resolveItems(idx, (java.util.List) list)));
        return Unit.INSTANCE;
    }

    private static final int resolveCount(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return ((Number) state2.getValue()).intValue();
    }

    static {
        short shortVal = 34;
        byte byteVal = 0;
        factor = ComposeUnits.dp((float) shortVal);
        shortVal = (byte) 28;
        byteVal = 0;
        secondaryFactor = ComposeUnits.dp((float) shortVal);
        float floatVal = secondaryFactor;
        byteVal = 12;
        float floatVal2 = ComposeUnits.dp((float) byteVal);
        altFactor = ComposeUnits.dp(floatVal + floatVal2 + 0.0F);
        shortVal = 300;
        fallbackFactor = ComposeUnits.dp((float) shortVal);
    }

    private static final void renderPanelAlt(boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1547079675);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state2 = (MutableState) remembered;
            remembered = canHandleUiStateSecondary(state2);
            matched = false;
            Object remembered2 = ComposeStateUtils.remember(composer2, () -> new RouteEditorItemPicker.AsyncTask(state2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 0);
            String str = canHandleUiStateSecondary(state2) ? "Click again to clear" : "Clear";
            matched = canHandleUiStateSecondary(state2);
            remembered = str;
            remembered2 = "trash-2";
            boolean matched2 = flag;
            boolean matched3 = (index & 112) == 32;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                String text = "trash-2";
                Function0 action2 = () -> RouteEditorItemPicker.resolveCallback(action, state2);
                remembered = str;
                remembered2 = text;
                matched2 = flag;
                composer2.updateRememberedValue(action2);
                item = action2;
            }
            RouteDropdownMenu.renderPanel((String) remembered, (String) remembered2, matched2, (Function0) item, matched, composer2, 48 | 896 & index << 6, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanel(flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderPanelExtra(List list, int idx, int offset, boolean flag, Function1 callback, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-808714822);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(offset) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changedInstance(callback) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            Object obj = composer2.rememberedValue();
            boolean matched = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                FocusRequester focusRequester = new FocusRequester();
                composer2.updateRememberedValue(focusRequester);
                item = focusRequester;
            } else {
                item = obj;
            }
            FocusRequester focusRequester2 = (FocusRequester) item;
            Object cachedValue = composer2.rememberedValue();
            boolean matched2 = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = cachedValue;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = FocusInteractionKt.collectIsFocusedAsState(mutableInteractionSource2, composer2, 6);
            matched = false;
            matched2 = false;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(""));
            MutableState state3 = (MutableState) item;
            obj = StringsKt.trim(resolveText(state3)).toString();
            matched = list.size() >= idx;
            matched2 = ((CharSequence) obj).length() > 0 && list.contains(obj);
            boolean matched3 = ((CharSequence) obj).length() > 0 && !matched && !matched2;
            boolean matched4 = composer2.changed(matched3) | (index & 57344) == 16384 | composer2.changed(obj);
            boolean matched5 = false;
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched4 && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                final java.lang.String captured1 = (String) obj;
                Function0 action = () -> RouteEditorItemPicker.resolveEnabled(matched3, callback, captured1, state3);
                composer2.updateRememberedValue(action);
                item = action;
            }
            Function0 action2 = (Function0) item;
            long val;
            if (canHandleSnakeMessageSecondary(state)) {
                composer2.startReplaceGroup(214161133);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(214162117);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            item = Unit.INSTANCE;
            matched5 = (index & 7168) == 2048;
            Object cachedValue3 = composer2.rememberedValue();
            short mask = 0;
            Object item2;
            if (!matched5 && cachedValue3 != Composer.Companion.getEmpty()) {
                item2 = cachedValue3;
            } else {
                Unit unit = (Unit) item;
                item2 = new RouteEditorItemPicker.SecondaryAsyncTask(flag, focusRequester2, null);
                item = unit;
                Function2 block2 = (Function2) item2;
                composer2.updateRememberedValue(block2);
                item2 = block2;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 6);
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), factor), resolveTimestamp(state4), null, 2);
            cachedValue2 = Alignment.Companion.getCenterVertically();
            mask = 384;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, (Vertical) cachedValue2, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.width(Modifier.Companion, secondaryFactor);
            Alignment centerEnd = Alignment.Companion.getCenterEnd();
            byte sizeDp = 54;
            boolean matched6 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(centerEnd, matched6);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            renderPanelAlt("plus", "Add item", matched3, null, false, matched3, action2, composer2, 54, 24);
            composer2.endNode();
            item = Modifier.Companion;
            byte sizeDp2 = 12;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            String text = resolveText(state3);
            boolean matched7 = !matched;
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777212, null);
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
            Modifier modifier5 = resolveModifier(FocusRequesterModifierKt.focusRequester(ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), focusRequester2), action2);
            item = text;
            boolean matched8 = (index & 896) == 256;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched8 && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                item2 = ((kotlin.jvm.functions.Function1) str -> RouteEditorItemPicker.resolveCount(offset, state3, (java.lang.String) str));
                item = text;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            final boolean captured2 = matched;
            BasicTextFieldKt.BasicTextField((String) item, (Function1) item2, modifier5, matched7, false, textStyle, null, null, true, 0, 0, null, null, mutableInteractionSource2, solidColor, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-1703928583, true, ((kotlin.jvm.functions.Function3) (block, composer, number) -> RouteEditorItemPicker.renderPanelAlt(captured2, idx, state3, (kotlin.jvm.functions.Function2) block, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 100663296, 199680, 7888);
            AnimatedVisibilityKt.AnimatedVisibility(rowScope, matched2, null, ComposeInteraction.fadeIn(null, 0.0F, 3), ComposeInteraction.fadeOut(null, 0.0F, 3), null, RouteEditorItemPicker.AddItemDialog.INSTANCE.getSecondaryComposableContent(), composer2, 1600512 | 14 & index2, 18);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanel(list, idx, offset, flag, callback, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final int resolveCountSecondary(MutableState state) {
        return resolveCount(state);
    }

    public static final Unit renderPanel(int idx, String str, int index, boolean flag, boolean flag2, Function1 callback, Function1 callback2, Function0 action, int offset, Composer composer, int changed) {
        renderPanel(idx, str, index, flag, flag2, callback, callback2, action, composer, RecomposeScopeImplKt.updateChangedFlags(offset | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, String str2, boolean flag, Modifier modifier, boolean flag2, boolean flag3, Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(str, str2, flag, modifier, flag2, flag3, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveFocusManager(FocusManager focusManager) {
        ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager, false, 1, null);
        return Unit.INSTANCE;
    }

    private static final void updateUiStateSecondaryAlt(MutableState state, int idx) {
        Integer intVal = idx;
        state.setValue(intVal);
    }

    public static final Unit resolveHandlerAlt(Function1 callback) {
        callback.invoke(1);
        return Unit.INSTANCE;
    }

    private static final float resolveFactor(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    private static final void renderPanel(int idx, String str, int offset, boolean flag, boolean flag2, Function1 callback, Function1 callback2, Function0 action, Composer composer2, int primaryChanged) {
        composer2 = composer2.startRestartGroup(1158095745);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (composer2.changed(idx) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(offset) ? 256 : 128;
        }
        if ((primaryChanged & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((primaryChanged & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if ((primaryChanged & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((primaryChanged & 1572864) == 0) {
            index |= composer2.changedInstance(callback2) ? 1048576 : 524288;
        }
        if ((primaryChanged & 12582912) == 0) {
            index |= composer2.changedInstance(action) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                FocusRequester focusRequester = new FocusRequester();
                composer2.updateRememberedValue(focusRequester);
                item = focusRequester;
            } else {
                item = obj;
            }
            FocusRequester focusRequester2 = (FocusRequester) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource3 = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource3);
                item = mutableInteractionSource3;
            } else {
                item = cachedValue;
            }
            MutableInteractionSource mutableInteractionSource4 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = FocusInteractionKt.collectIsFocusedAsState(mutableInteractionSource2, composer2, 6);
            obj = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource4, composer2, 6);
            matched = (index & 112) == 32;
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched2 = false;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                MutableState state2 = ComposeStateUtils.mutableStateOf(KotlinReflectBridge.newSynthetic(TextFieldValue.class, "(Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", str, TextRangeKt.TextRange(str.length()), null, 4, null));
                composer2.updateRememberedValue(state2);
                item = state2;
            }
            MutableState state3 = (MutableState) item;
            androidx.compose.runtime.State state4 = SnapshotStateKt.rememberUpdatedState(str, composer2, 14 & index >> 3);
            androidx.compose.runtime.State state5 = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 15);
            long val;
            if (canHandleSnakeMessageFallback(state)) {
                composer2.startReplaceGroup(533509780);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color;
            } else if (canHandleSnakeMessage((androidx.compose.runtime.State) obj)) {
                composer2.startReplaceGroup(533511860);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(533513324);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state6 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (canHandleSnakeMessageFallback(state)) {
                composer2.startReplaceGroup(533516750);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(533518195);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            cachedValue2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            matched2 = canHandleSnakeMessage((androidx.compose.runtime.State) obj) || canHandleSnakeMessageFallback(state);
            androidx.compose.runtime.State state7 = AnimateAsStateKt.animateFloatAsState(matched2 ? 1.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30);
            Modifier modifier = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), factor), resolveTimestampSecondary(state6), null, 2), mutableInteractionSource4, false, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text = String.valueOf(idx);
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            long val3 = resolveTimestampExtra((androidx.compose.runtime.State) cachedValue2);
            long sp = TextUnitKt.getSp(11);
            int index2 = ComposeGraphics.textAlignEnd();
            item = ComposeLayout.width(Modifier.Companion, secondaryFactor);
            boolean matched3 = false;
            Object cachedValue3 = composer2.rememberedValue();
            Object item2;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Modifier modifier3 = (Modifier) item;
                item2 = InteractionSourceKt.MutableInteractionSource();
                item = modifier3;
                MutableInteractionSource mutableInteractionSource5 = (MutableInteractionSource) item2;
                composer2.updateRememberedValue(mutableInteractionSource5);
                item2 = mutableInteractionSource5;
            } else {
                item2 = cachedValue3;
            }
            item2 = (MutableInteractionSource) item2;
            Object item3 = null;
            boolean matched4 = false;
            Object item4 = null;
            Object item5 = null;
            matched3 = composer2.changed(state3);
            cachedValue3 = composer2.rememberedValue();
            Object item6;
            if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
                item6 = cachedValue3;
            } else {
                Object item7 = null;
                Object item8 = null;
                boolean matched5 = false;
                Object item9 = null;
                MutableInteractionSource mutableInteractionSource6 = (MutableInteractionSource) item2;
                Modifier modifier4 = (Modifier) item;
                KFunction focusAtEndRef = new RouteEditorItemPicker.FocusAtEndRef(focusRequester2, state3);
                item = modifier4;
                item2 = mutableInteractionSource6;
                item3 = item9;
                matched4 = matched5;
                item4 = item8;
                item5 = item7;
                composer2.updateRememberedValue(focusAtEndRef);
                item6 = focusAtEndRef;
            }
            Modifier modifier5 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item2, (Indication) item3, matched4, (String) item4, (Role) item5, (Function0) item6, 28), PointerIcon.Companion.getText(), false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier5, val3, null, sp, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index2), 0L, 0, false, 0, 0, null, mono_style, composer2, 24576, 0, 130024);
            item = Modifier.Companion;
            byte sizeDp = 12;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp)), composer2, 6);
            TextFieldValue textFieldValue2 = resolveTextField(state3);
            mono_style = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777212, null);
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
            item = FocusRequesterModifierKt.focusRequester(ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), focusRequester2);
            boolean matched6 = composer2.changed(state3) | composer2.changed(state4) | composer2.changed(state5);
            Object remembered1 = composer2.rememberedValue();
            if (!matched6 && remembered1 != Composer.Companion.getEmpty()) {
                item2 = remembered1;
            } else {
                Modifier modifier6 = (Modifier) item;
                matched3 = false;
                item2 = ((kotlin.jvm.functions.Function1) focusState -> RouteEditorItemPicker.resolveUiState(state3, state4, state5, (androidx.compose.ui.focus.FocusState) focusState));
                item = modifier6;
                Function1 callback3 = (Function1) item2;
                composer2.updateRememberedValue(callback3);
                item2 = callback3;
            }
            item = FocusChangedModifierKt.onFocusChanged((Modifier) item, (Function1) item2);
            matched6 = composer2.changedInstance(focusManager);
            Object remembered2 = composer2.rememberedValue();
            if (!matched6 && remembered2 != Composer.Companion.getEmpty()) {
                item2 = remembered2;
            } else {
                Modifier modifier7 = (Modifier) item;
                matched3 = false;
                item2 = ((kotlin.jvm.functions.Function0) () -> RouteEditorItemPicker.resolveFocusManager(focusManager));
                item = modifier7;
                Function0 action2 = (Function0) item2;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            }
            Modifier modifier8 = resolveModifier((Modifier) item, (Function0) item2);
            item = textFieldValue2;
            matched6 = (index & 896) == 256 | composer2.changed(state3);
            Object remembered3 = composer2.rememberedValue();
            if (!matched6 && remembered3 != Composer.Companion.getEmpty()) {
                item2 = remembered3;
            } else {
                matched3 = false;
                item2 = ((kotlin.jvm.functions.Function1) textFieldValue -> RouteEditorItemPicker.resolveCountAlt(offset, state3, (androidx.compose.ui.text.input.TextFieldValue) textFieldValue));
                item = textFieldValue2;
                Function1 callback4 = (Function1) item2;
                composer2.updateRememberedValue(callback4);
                item2 = callback4;
            }
            BasicTextFieldKt.BasicTextField((TextFieldValue) item, (Function1) item2, modifier8, false, false, mono_style, null, null, true, 0, 0, null, null, mutableInteractionSource2, solidColor, RouteEditorItemPicker.AddItemDialog.INSTANCE.getComposableContent(), composer2, 100663296, 199680, 7896);
            item = Modifier.Companion;
            byte sizeDp2 = 6;
            item = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            boolean changed = composer2.changed(state7);
            Object cachedValue4 = composer2.rememberedValue();
            matched6 = false;
            if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                Modifier modifier9 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> RouteEditorItemPicker.resolveSnakeMessage(state7, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier9;
                Function1 callback5 = (Function1) item2;
                composer2.updateRememberedValue(callback5);
                item2 = callback5;
            }
            Modifier modifier10 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2);
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 2;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            cachedValue4 = horizontalOrVertical;
            short mask2 = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy((Horizontal) cachedValue4, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier10);
            item = "arrow-up";
            item2 = "Move up";
            boolean matched7 = matched2 && flag;
            Object item10 = null;
            boolean matched8 = false;
            boolean matched9 = false;
            boolean matched10 = (index & 3670016) == 1048576;
            Object cachedValue5 = composer2.rememberedValue();
            if (!matched10 && cachedValue5 != Composer.Companion.getEmpty()) {
                item6 = cachedValue5;
            } else {
                boolean matched11 = false;
                boolean matched12 = false;
                Object item11 = null;
                boolean matched13 = matched7;
                String text2 = "Move up";
                String text3 = "arrow-up";
                Function0 action3 = () -> RouteEditorItemPicker.resolveHandlerSecondary(callback2);
                item = text3;
                item2 = text2;
                matched7 = matched13;
                item10 = item11;
                matched8 = matched12;
                matched9 = matched11;
                composer2.updateRememberedValue(action3);
                item6 = action3;
            }
            renderPanelAlt((String) item, (String) item2, matched7, (Modifier) item10, matched8, matched9, (Function0) item6, composer2, 54, 56);
            item = "arrow-down";
            item2 = "Move down";
            boolean matched14 = matched2 && flag2;
            Object item12 = null;
            boolean matched15 = false;
            boolean matched16 = false;
            matched10 = (index & 3670016) == 1048576;
            cachedValue5 = composer2.rememberedValue();
            if (!matched10 && cachedValue5 != Composer.Companion.getEmpty()) {
                item6 = cachedValue5;
            } else {
                boolean matched17 = false;
                boolean matched18 = false;
                Object item13 = null;
                boolean matched19 = matched14;
                String text4 = "Move down";
                String text5 = "arrow-down";
                Function0 action4 = () -> RouteEditorItemPicker.resolveHandlerAlt(callback2);
                item = text5;
                item2 = text4;
                matched14 = matched19;
                item12 = item13;
                matched15 = matched18;
                matched16 = matched17;
                composer2.updateRememberedValue(action4);
                item6 = action4;
            }
            renderPanelAlt((String) item, (String) item2, matched14, (Modifier) item12, matched15, matched16, (Function0) item6, composer2, 54, 56);
            renderPanelAlt("trash-2", "Remove", matched2, null, true, false, action, composer2, 24630 | 3670016 & index >> 3, 40);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanel(idx, str, offset, flag, flag2, callback, callback2, action, primaryChanged, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final TextFieldValue resolveTextField(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (TextFieldValue) state2.getValue();
    }

    public static final List resolveItems(int idx, int offset, List list) {
        int index = idx + offset;
        List list2;
        if (((0 <= idx) && (idx < list.size())) && ((0 <= index) && (index < list.size()))) {
            List list3 = CollectionsKt.toMutableList(list);
            list3.add(index, list3.remove(idx));
            list2 = list3;
        } else {
            list2 = list;
        }
        return list2;
    }

    public static final List resolveItemsAlt(int idx, String str, List list) {
        List list2;
        if (!(0 <= idx) || (idx >= list.size())) {
            list2 = list;
        } else if (StringsKt.isBlank(str)) {
            Iterable iterable = list;
            Collection list3 = new ArrayList();
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                if (index2 != idx) {
                    list3.add(item);
                }
            }
            list2 = (List) list3;
        } else {
            Iterable iterable2 = list;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            int index3 = 0;
            for (Object item2 : iterable2) {
                int index4 = index3++;
                if (index4 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String text = (String) item2;
                list4.add(index4 == idx ? StringsKt.trim(str).toString() : text);
            }
            list2 = (List) list4;
        }
        return list2;
    }

    public static final Unit renderContent(StringListSettingState stringListSettingState, Function1 callback, androidx.compose.runtime.State state, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            renderPanel(resolveItemsAlt(state), stringListSettingState.getMinEntries(), stringListSettingState.getMaxEntries(), callback, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampExtra(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveHandlerSecondary(Function1 callback) {
        callback.invoke(-1);
        return Unit.INSTANCE;
    }

    public static final void renderPanelAlt(StringListSettingState stringListSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-310779181);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(stringListSettingState) : composer2.changedInstance(stringListSettingState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = stringListSettingState.observeAsState(composer2, StringListSettingState.STABILITY_FLAGS | 14 & index);
            boolean flag = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state3 = (MutableState) remembered;
            flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(stringListSettingState);
            remembered = ComposeStateUtils.remember(composer2, flag, () -> (Function1) (callback -> RouteEditorItemPicker.resolveEntry(stringListSettingState, (kotlin.jvm.functions.Function1) callback)));
            Function1 callback3 = (Function1) remembered;
            String name = stringListSettingState.getSetting().getName();
            String description = stringListSettingState.getSetting().getDescription();
            boolean matched = canHandleUiState(state3);
            RouteDropdownMenu.renderPanel(name, description, matched, ComposableLambdaKt.rememberComposableLambda(-2121080012, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderContent(state, state3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(1828971539, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderContent(stringListSettingState, callback3, state, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), modifier, composer2, 27648 | 458752 & index << 12, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanelSecondary(stringListSettingState, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderPanelAlt(String str, String str2, boolean flag, Modifier modifier, boolean flag2, boolean flag3, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(621503760);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(flag3) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(action) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 32) != 0) {
                flag3 = false;
            }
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
            long val;
            if (flag2) {
                composer2.startReplaceGroup(264671510);
                long color = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(264672285);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(flag && canHandleSnakeMessageAlt(state) ? ComposeGraphics.colorWithAlpha(val2, 0.14F) : (flag && flag3 ? ComposeGraphics.colorWithAlpha(val2, 0.1F) : ComposeGraphics.colorTransparent()), null, null, null, composer2, 0, 14);
            long val3;
            if (!flag) {
                composer2.startReplaceGroup(264684003);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.25F);
                composer2.endReplaceGroup();
                val3 = color3;
            } else if (!canHandleSnakeMessageAlt(state) && !flag3) {
                composer2.startReplaceGroup(264687165);
                long color4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color4;
            } else {
                composer2.startReplaceGroup(264685910);
                composer2.endReplaceGroup();
                val3 = val2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            byte sizeDp = 24;
            item = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), resolveTimestampAlt((androidx.compose.runtime.State) obj), null, 2), mutableInteractionSource2, null, flag, null, null, action, 24), flag ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            long val4 = resolveTimestampFallback(state2);
            item = Modifier.Companion;
            byte sizeDp3 = 12;
            Modifier modifier4 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, str2, modifier4, val4, composer2, 384 | Painter.$stable | 112 & index, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured4 = modifier;
            final boolean captured5 = flag2;
            final boolean captured6 = flag3;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorItemPicker.renderPanelAlt(str, str2, flag, captured4, captured5, captured6, action, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void updateUiStateEntry(MutableState state, TextFieldValue textFieldValue) {
        state.setValue(textFieldValue);
    }

    private static final Modifier resolveModifier(Modifier modifier, Function0 action) {
        return KeyInputModifierKt.onPreviewKeyEvent(modifier, new RouteEditorItemPicker.ActionCallback(action));
    }

    public static final Unit renderPanelSecondary(StringListSettingState stringListSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(stringListSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final List resolveItems(int idx, List list) {
        List list2;
        if ((0 <= idx) && (idx < list.size())) {
            Iterable iterable = list;
            Collection list3 = new ArrayList();
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                if (index2 != idx) {
                    list3.add(item);
                }
            }
            list2 = (List) list3;
        } else {
            list2 = list;
        }
        return list2;
    }

    public static final List extractItems(int idx, String str, List list) {
        return list.size() < idx && !list.contains(str) ? CollectionsKt.plus(list, str) : list;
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
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!RouteEditorItemPicker.canHandleUiStateAlt(this.uiState)) {
                        return Unit.INSTANCE;
                    }
                    long val = DurationKt.toDuration(3, DurationUnit.SECONDS);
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
            RouteEditorItemPicker.updateUiStateSecondary(this.uiState, false);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorItemPicker.AsyncTask(this.uiState, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorItemPicker.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActionCallback implements Function1 {

        public final Function0 callback;

        public ActionCallback(Function0 callback2) {
            this.callback = callback2;
        }

        public final Boolean resolveFlag(Object obj) {
            boolean flag;
            if (!ComposeUiReflectBridge.KeyEventType_equals_impl0(ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj), ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion)) || !ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.Enter) && !ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.NumPadEnter)) {
                flag = false;
            } else {
                this.callback.invoke();
                flag = true;
            }
            return flag;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final boolean enabled;

        public final FocusRequester focusRequester;

        public SecondaryAsyncTask(boolean enabled2, FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled2;
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.enabled) {
                        ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorItemPicker.SecondaryAsyncTask(this.enabled, this.focusRequester, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorItemPicker.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class FocusAtEndRef extends FunctionReferenceImpl implements Function0 {

        public final FocusRequester focusRequester;

        public final MutableState uiState;

        public FocusAtEndRef(FocusRequester focusRequester2, MutableState uiState2) {
            super(0, Kotlin.class, "focusAtEnd", "EntryRow$focusAtEnd(Landroidx/compose/ui/focus/FocusRequester;Landroidx/compose/runtime/MutableState;)V", 0);
            this.focusRequester = focusRequester2;
            this.uiState = uiState2;
        }

        public final void updateFocusRequester() {
            RouteEditorItemPicker.updateFocusRequesterSecondary(this.focusRequester, this.uiState);
        }

        @Override
        public Object invoke() {
            this.updateFocusRequester();
            return Unit.INSTANCE;
        }
    }

    public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int count;

        public int label;

        public final List items;

        public final ScrollState scrollState;

        public final MutableState uiState;

        public AltAsyncTask(List items2, ScrollState scrollState2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.items = items2;
            this.scrollState = scrollState2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int idx;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    idx = this.items.size() > RouteEditorItemPicker.resolveCountSecondary(this.uiState) ? 1 : 0;
                    RouteEditorItemPicker.updateUiStateExtra(this.uiState, this.items.size());
                    if (idx == 0) {
                        return Unit.INSTANCE;
                    }
                    Function1 callback = number -> RouteEditorItemPicker.AltAsyncTask.resolveTimestamp(KotlinReflectBridge.unboxLong(number));
                    Continuation continuation = this;
                    this.count = idx;
                    this.label = 1;
                    if (MonotonicFrameClockKt.withFrameNanos(callback, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    idx = this.count;
                    ResultKt.throwOnFailure(obj);
                    break;
                case 2:
                    idx = this.count;
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ScrollState scrollState2 = this.scrollState;
            int maxValue = this.scrollState.getMaxValue();
            Continuation continuation2 = this;
            this.count = idx;
            this.label = 2;
            return ComposeUiReflectBridge.ScrollState_animateScrollTo$default(scrollState2, maxValue, null, continuation2, 2, null) == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteEditorItemPicker.AltAsyncTask(this.items, this.scrollState, this.uiState, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((RouteEditorItemPicker.AltAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit resolveTimestamp(long longVal) {
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

   public final static class AddItemDialog {
      public static final RouteEditorItemPicker.AddItemDialog INSTANCE = new RouteEditorItemPicker.AddItemDialog();
      public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(-2026343198, false, ((kotlin.jvm.functions.Function3) (block, composer, number) -> RouteEditorItemPicker.AddItemDialog.renderPanel((kotlin.jvm.functions.Function2) block, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function3 secondaryComposableContent = ComposableLambdaKt.composableLambdaInstance(554705150, false, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> RouteEditorItemPicker.AddItemDialog.renderContent((androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableContent() {
         return composableContent;
      }

      public final Function3 getSecondaryComposableContent() {
         return secondaryComposableContent;
      }

      @Composable
      @ComposableInferredTarget(
         scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]"
      )
      public static final Unit renderPanel(Function2 block, Composer composer, int idx) {
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (composer.changedInstance(block) ? 4 : 2);
         }

         if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment centerStart = Alignment.Companion.getCenterStart();
            byte sizeDp = 54;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            block.invoke(composer, 14 & index);
            composer.endNode();
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F);
            long sp = TextUnitKt.getSp(11);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 12;
            Modifier modifier = ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, ComposeUnits.dp((float)sizeDp), 0.0F, 11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "Already in the list", modifier, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24630, 0, 131048
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
