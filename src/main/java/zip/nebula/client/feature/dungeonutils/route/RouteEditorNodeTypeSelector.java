package zip.nebula.client.feature.dungeonutils.route;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextMeasurerHelperKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class RouteEditorNodeTypeSelector {

    public static final float factor;

    public static final float secondaryFactor;

    public static final long timestamp = TextUnitKt.getSp(13);

    public static final float altFactor;

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean canHandleUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Unit resolveUiState(MutableState state) {
        updateUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, String str, androidx.compose.runtime.State state, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (idx == resolveCount(state)) {
                composer.startReplaceGroup(1832596967);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(1832597957);
                long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long val3 = timestamp;
            long sp = TextUnitKt.getSp(16);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val2, null, val3, null, null, null, 0L, null, null, sp, 0, false, 0, 0, null, body_style, composer, 24576, 48, 129002);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntry(SelectorSettingState selectorSettingState, int idx, MutableState state) {
        selectorSettingState.updateValue(Integer.valueOf(idx));
        updateUiState(state, false);
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final int resolveCount(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).intValue();
    }

    private static final float resolveFactor(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    private static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final void renderPanel(SelectorSettingState selectorSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-156615628);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(selectorSettingState) : composer2.changedInstance(selectorSettingState)) ? 4 : 2);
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
            androidx.compose.runtime.State state = selectorSettingState.observeAsState(composer2, SelectorSettingState.COMPOSE_STABILITY | 14 & index);
            String[] options = selectorSettingState.getOptions();
            TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer2, 0, 1);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean flag = false;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            List list = ArraysKt.toList(options);
            flag = composer2.changed(list) | composer2.changed(density);
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                String[] strs = options;
                if (options.length == 0) {
                    item = null;
                } else {
                    String str = options[0];
                    int index2 = 0;
                    long val = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, str, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, timestamp, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null), 0, false, 0, 0L, null, null, null, false, null, 2036, null));
                    Comparable comparable = (int) (val >> 32);
                    index2 = 1;
                    int lastIndex = ArraysKt.getLastIndex(options);
                    for (; index2 <= lastIndex; index2++) {
                            String text = strs[index2];
                            long val2 = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, text, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, timestamp, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null), 0, false, 0, 0L, null, null, null, false, null, 2036, null));
                            Comparable comparable2 = (int) (val2 >> 32);
                            if (comparable.compareTo(comparable2) < 0) {
                                comparable = comparable2;
                            }
                    }
                    item = comparable;
                }
                int index3 = (Integer) item != null ? (Integer) item : 0;
                float amount = ComposeUnits.densityToDp(density, index3);
                float amount2 = altFactor;
                Dp dp = ComposeUnits.dpBox(ComposeUnits.dpUnbox((Dp) RangesKt.coerceIn(ComposeUnits.dpBox(ComposeUnits.dp(amount + amount2 + 0.0F)), ComposeUnits.dpBox(factor), ComposeUnits.dpBox(secondaryFactor))));
                composer2.updateRememberedValue(dp);
                item = dp;
            }
            float amount3 = ComposeUnits.dpUnbox((Dp) item);
            flag = false;
            cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = cachedValue;
            }
            MutableState state3 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state4 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), !canHandleUiState(state3) && !canHandleSnakeMessage(state4) ? 0.05F : 0.08F), null, "SelectorBg", null, composer2, 384, 10);
            long val3;
            if (canHandleUiState(state3)) {
                composer2.startReplaceGroup(-183721279);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color;
            } else if (canHandleSnakeMessage(state4)) {
                composer2.startReplaceGroup(-183719194);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val3 = color2;
            } else {
                composer2.startReplaceGroup(-183717573);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color3;
            }
            cachedValue = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, "SelectorBorder", null, composer2, 384, 10);
            androidx.compose.runtime.State state5 = AnimateAsStateKt.animateFloatAsState(canHandleUiState(state3) ? 180.0F : 0.0F, null, 0.0F, "ChevronRotation", null, composer2, 3072, 22);
            Modifier modifier2 = ComposeLayout.width(modifier, amount3);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), resolveTimestampSecondary((androidx.compose.runtime.State) obj), null, 2);
            byte sizeDp2 = 1;
            item = ComposeInteraction.pointerHoverIcon(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp2), resolveTimestamp((androidx.compose.runtime.State) cachedValue), NebulaUiPrimitives.getCORNER_SHAPE()), PointerIcon.Companion.getHand(), false, 2);
            Object mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched2 = false;
            Object item3 = null;
            Object item4 = null;
            Object cachedValue2 = composer2.rememberedValue();
            short mask = 0;
            Object item5;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                boolean matched3 = false;
                Object item8 = null;
                Modifier modifier4 = (Modifier) item;
                Function0 action = () -> RouteEditorNodeTypeSelector.resolveUiStateSecondary(state3);
                item = modifier4;
                mutableInteractionSource3 = mutableInteractionSource2;
                item2 = item8;
                matched2 = matched3;
                item3 = item7;
                item4 = item6;
                composer2.updateRememberedValue(action);
                item5 = action;
            } else {
                item5 = cachedValue2;
            }
            item = ComposeInteraction.clickable((Modifier) item, ((MutableInteractionSource) mutableInteractionSource3), (Indication) item2, matched2, (String) item3, (Role) item4, (Function0) item5, 28);
            sizeDp2 = 12;
            Modifier modifier5 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(spaceBetween, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = (String) ArraysKt.getOrNull(options, resolveCount(state));
            if (item == null) {
                item = "Unknown";
            }
            String text2 = (String) item;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long val4 = timestamp;
            long sp = TextUnitKt.getSp(16);
            int index4 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier7 = rowScope.weight(Modifier.Companion, 1.0F, false);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, modifier7, color4, null, val4, null, null, null, 0L, null, null, sp, index4, false, 1, 0, null, body_style, composer2, 24576, 25008, 108520);
            item = Modifier.Companion;
            byte sizeDp3 = 8;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            long val5;
            if (canHandleUiState(state3)) {
                composer2.startReplaceGroup(-906191881);
                long color5 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val5 = color5;
            } else {
                composer2.startReplaceGroup(-906190889);
                long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val5 = color6;
            }
            long val6 = val5;
            item = Modifier.Companion;
            byte sizeDp4 = 10;
            boolean matched4 = false;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4));
            matched4 = composer2.changed(state5);
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched4 && cachedValue3 != Composer.Companion.getEmpty()) {
                mutableInteractionSource3 = cachedValue3;
            } else {
                Modifier modifier8 = (Modifier) item;
                Function1 callback = graphicsLayerScope -> RouteEditorNodeTypeSelector.resolveSnakeMessage(state5, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier8;
                Object callback2 = callback;
                composer2.updateRememberedValue(callback2);
                mutableInteractionSource3 = ((callback2));
            }
            Modifier modifier9 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) mutableInteractionSource3);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Dropdown", modifier9, val6, composer2, 48 | Painter.$stable, 0);
            composer2.endNode();
            boolean matched5 = canHandleUiState(state3);
            cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                boolean matched6 = matched5;
                Object action2 = (kotlin.jvm.functions.Function0) (() -> RouteEditorNodeTypeSelector.resolveUiState(state3));
                matched5 = matched6;
                composer2.updateRememberedValue(action2);
                mutableInteractionSource3 = ((action2));
            } else {
                mutableInteractionSource3 = cachedValue2;
            }
            NebulaDropdownMenu.renderSection(matched5, (Function0) mutableInteractionSource3, amount3, 0.0F, 0L, null, null, ComposableLambdaKt.rememberComposableLambda(87068283, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RouteEditorNodeTypeSelector.renderContent(options, selectorSettingState, state, state3, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 12582960, 120);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorNodeTypeSelector.renderPanel(selectorSettingState, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static {
        short shortVal = 160;
        byte byteVal = 0;
        factor = ComposeUnits.dp((float) shortVal);
        shortVal = 360;
        byteVal = 0;
        secondaryFactor = ComposeUnits.dp((float) shortVal);
        byte byteVal2 = 12;
        byteVal = 0;
        float floatVal = ComposeUnits.dp((float) byteVal2);
        byteVal = 2;
        float floatVal2 = ComposeUnits.dp(floatVal * (float) byteVal + 0.0F);
        byteVal = 8;
        float floatVal3 = ComposeUnits.dp((float) byteVal);
        float floatVal4 = ComposeUnits.dp(floatVal2 + floatVal3 + 0.0F);
        byteVal = 10;
        float floatVal5 = ComposeUnits.dp((float) byteVal);
        altFactor = ComposeUnits.dp(floatVal4 + floatVal5 + 0.0F);
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        updateUiState(state, !canHandleUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveSnakeMessage(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(resolveFactor(state));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String[] strs, SelectorSettingState selectorSettingState, androidx.compose.runtime.State state, MutableState state2, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            String[] strs2 = strs;
            int index = 0;
            int index2 = 0;
            for (int i = strs.length; index2 < i; index2++) {
                String str = strs2[index2];
                int index3 = index++;
                boolean flag = index3 == resolveCount(state);
                boolean matched = composer2.changedInstance(selectorSettingState) | composer2.changed(index3);
                Object remembered = ComposeStateUtils.remember(composer2, matched, () -> (Function0) (() -> RouteEditorNodeTypeSelector.resolveEntry(selectorSettingState, index3, state2)));
                NebulaDropdownMenu.renderSection((Function0) remembered, null, flag, null, ComposableLambdaKt.rememberComposableLambda(-230495014, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteEditorNodeTypeSelector.renderContent(index3, str, state, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 10);
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(SelectorSettingState selectorSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanel(selectorSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final void updateUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }
}
