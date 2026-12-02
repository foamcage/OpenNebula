package zip.nebula.client.ui.widget.input;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.ui.compose.runtime.NavController;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.LocalNavController;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.RouteSettingDescriptor;
public final class RouteSelectorWidget {

    public static final float FACTOR;

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(getFactor(state));
        return Unit.INSTANCE;
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final void resetUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit renderContent(String str, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (str.length() == 0) {
                composer.startReplaceGroup(-66417547);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(-66416555);
                long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("No route selected", null, val2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(NamedSettingOption namedSettingOption, String str, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String displayName = namedSettingOption.getDisplayName();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (Objects.equals(namedSettingOption.getDisplayName(), str)) {
                composer.startReplaceGroup(1832681944);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(1832682934);
                long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long sp = TextUnitKt.getSp(13);
            int index = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(displayName, null, val2, null, sp, null, null, null, 0L, null, null, 0L, index, false, 1, 0, null, body_style, composer, 24576, 24960, 110570);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final int resolveCount(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
    }

    private static final void resetUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void processUiState(MutableState state, String str) {
        resetUiStateAlt(state, str);
    }

    public static final void renderSection(RouteSettingDescriptor routeSettingDescriptor, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1824990644);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(routeSettingDescriptor) : composer2.changedInstance(routeSettingDescriptor)) ? 4 : 2);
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
            RouteOptionSetting route = routeSettingDescriptor.getRoute();
            CompositionLocal composition_local = LocalNavController.getCOMPOSITION_LOCAL();
            boolean flag = false;
            Object obj = composer2.consume(composition_local);
            NavController navController = (NavController) obj;
            NamedSettingOption value = (NamedSettingOption) routeSettingDescriptor.observeAsState(composer2, 14 & index).getValue();
            flag = false;
            Object cachedValue = composer2.rememberedValue();
            Object item3;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableIntState intState = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(intState);
                item3 = intState;
            } else {
                item3 = cachedValue;
            }
            MutableIntState intState2 = (MutableIntState) item3;
            item3 = route;
            flag = false;
            cachedValue = composer2.rememberedValue();
            Object item4;
            if (cachedValue == Composer.Companion.getEmpty()) {
                item4 = ((kotlin.jvm.functions.Function1) disposableEffectScope -> RouteSelectorWidget.resolveDisposableEffectResult(intState2, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                item3 = route;
                Function1 callback = (Function1) item4;
                composer2.updateRememberedValue(callback);
                item4 = callback;
            } else {
                item4 = cachedValue;
            }
            EffectsKt.DisposableEffect(item3, (Function1) item4, composer2, 48);
            String selectedOptionName = route.getSelectedOptionName();
            flag = route.isSelectedOptionValid();
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item3 = state;
            } else {
                item3 = cachedValue2;
            }
            obj = (MutableState) item3;
            Object cachedValue3 = composer2.rememberedValue();
            int index2 = 0;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf("");
                composer2.updateRememberedValue(state2);
                item3 = state2;
            } else {
                item3 = cachedValue3;
            }
            cachedValue = (MutableState) item3;
            matched = false;
            item3 = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item3;
            androidx.compose.runtime.State state3 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            matched = isUiState((MutableState) obj);
            index2 = resolveCount(intState2);
            boolean matched2 = composer2.changed(route) | composer2.changed(selectedOptionName) | composer2.changed(matched) | composer2.changed(value) | composer2.changed(index2);
            Object cachedValue4 = composer2.rememberedValue();
            boolean matched3 = false;
            if (!matched2 && cachedValue4 != Composer.Companion.getEmpty()) {
                item3 = cachedValue4;
            } else {
                Iterable items = RouteRegistry.INSTANCE.getItems();
                Collection list = new ArrayList();
                for (Object item : items) {
                    NamedSettingOption namedSettingOption = (NamedSettingOption) item;
                    if (route.isCompatibleOption(namedSettingOption)) {
                        list.add(item);
                    }
                }
                items = (List) list;
                List list2 = CollectionsKt.sortedWith(items, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         NamedSettingOption cmpNamedSettingOption = (NamedSettingOption)_cmpA1;
         Comparable cmpComparable = cmpNamedSettingOption.getDisplayName().toLowerCase(Locale.ROOT);
         cmpNamedSettingOption = (NamedSettingOption)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpNamedSettingOption.getDisplayName().toLowerCase(Locale.ROOT));
      }));
                composer2.updateRememberedValue(list2);
                item3 = list2;
            }
            cachedValue2 = (List) item3;
            String str = resolveText((MutableState) cachedValue);
            matched2 = composer2.changed(cachedValue2) | composer2.changed(str);
            cachedValue4 = composer2.rememberedValue();
            matched3 = false;
            if (!matched2 && cachedValue4 != Composer.Companion.getEmpty()) {
                item3 = cachedValue4;
            } else {
                Iterable iterable = (Iterable) cachedValue2;
                Collection list3 = new ArrayList();
                for (Object item2 : iterable) {
                    NamedSettingOption namedSettingOption2 = (NamedSettingOption) item2;
                    if (StringsKt.isBlank(resolveText((MutableState) cachedValue)) || StringsKt.contains(namedSettingOption2.getDisplayName(), resolveText((MutableState) cachedValue), true)) {
                        list3.add(item2);
                    }
                }
                List list4 = (List) list3;
                composer2.updateRememberedValue(list4);
                item3 = list4;
            }
            List list5 = (List) item3;
            item3 = isUiState((MutableState) obj);
            matched2 = false;
            Object cachedValue5 = composer2.rememberedValue();
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                Boolean boolVal = (Boolean) item3;
                matched3 = false;
                item4 = new RouteSelectorWidget.AsyncTask((MutableState) obj, (MutableState) cachedValue, null);
                item3 = boolVal;
                Function2 block = (Function2) item4;
                composer2.updateRememberedValue(block);
                item4 = block;
            } else {
                item4 = cachedValue5;
            }
            EffectsKt.LaunchedEffect(item3, (Function2) item4, composer2, 0);
            long val;
            if (!isUiState((MutableState) obj) && !isStateHolder(state3)) {
                composer2.startReplaceGroup(-1693157329);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-1693224816);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, "RouteSelectorBg", null, composer2, 384, 10);
            long val2;
            if (!flag) {
                composer2.startReplaceGroup(1469409466);
                long color3 = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else if (isUiState((MutableState) obj)) {
                composer2.startReplaceGroup(1469410849);
                long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else if (isStateHolder(state3)) {
                composer2.startReplaceGroup(1469412934);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val2 = color5;
            } else {
                composer2.startReplaceGroup(1469414367);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state5 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, "RouteSelectorBorder", null, composer2, 384, 10);
            androidx.compose.runtime.State state6 = AnimateAsStateKt.animateFloatAsState(isUiState((MutableState) obj) ? 180.0F : 0.0F, null, 0.0F, "RouteSelectorChevron", null, composer2, 3072, 22);
            Modifier modifier2 = ComposeLayout.width(modifier, FACTOR);
            byte sizeDp = 0;
            cachedValue4 = Alignment.Companion.getTopStart();
            matched3 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) cachedValue4, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            item3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            short mask = 32;
            item3 = ComposeLayout.height((Modifier) item3, ComposeUnits.dp((float) mask));
            mask = (byte) 6;
            item3 = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) mask))), resolveTimestamp(state4), null, 2);
            mask = (byte) 1;
            float dpSize = ComposeUnits.dp((float) mask);
            long val3 = resolveTimestampPrimary(state5);
            mask = (byte) 6;
            item3 = ComposeInteraction.pointerHoverIcon(ComposeGraphics.border((Modifier) item3, dpSize, val3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) mask))), PointerIcon.Companion.getHand(), false, 2);
            item4 = mutableInteractionSource2;
            Object item5 = null;
            boolean matched4 = false;
            Object item6 = null;
            Object item7 = null;
            Object cachedValue6 = composer2.rememberedValue();
            short mask2 = 0;
            Object item8;
            if (cachedValue6 == Composer.Companion.getEmpty()) {
                Object item9 = null;
                Object item10 = null;
                boolean matched5 = false;
                Object item11 = null;
                Modifier modifier4 = (Modifier) item3;
                final androidx.compose.runtime.MutableState captured1 = (MutableState) obj;
                Function0 action = () -> RouteSelectorWidget.resolveUiState(captured1);
                item3 = modifier4;
                item4 = mutableInteractionSource2;
                item5 = item11;
                matched4 = matched5;
                item6 = item10;
                item7 = item9;
                composer2.updateRememberedValue(action);
                item8 = action;
            } else {
                item8 = cachedValue6;
            }
            item3 = ComposeInteraction.clickable((Modifier) item3, (MutableInteractionSource) item4, (Indication) item5, matched4, (String) item6, (Role) item7, (Function0) item8, 28);
            mask = (byte) 10;
            Modifier modifier5 = ComposeLayout.paddingHVDefault((Modifier) item3, ComposeUnits.dp((float) mask), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask2 = 384;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (!flag) {
                composer2.startReplaceGroup(-1899388064);
                Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
                long color6 = ThemeColors.INSTANCE.error(composer2, 6);
                item3 = Modifier.Companion;
                byte sizeDp2 = 14;
                Modifier modifier7 = ComposeLayout.size((Modifier) item3, ComposeUnits.dp((float) sizeDp2));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Invalid route", modifier7, color6, composer2, 432 | Painter.$stable, 0);
                item3 = Modifier.Companion;
                byte sizeDp3 = 7;
                SpacerKt.Spacer(ComposeLayout.width((Modifier) item3, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1899076700);
                composer2.endReplaceGroup();
            }
            CharSequence text = selectedOptionName;
            if (text.length() == 0) {
                item3 = "Select a route...";
            } else {
                item3 = text;
            }
            String text2 = (String) item3;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val4;
            if (!flag) {
                composer2.startReplaceGroup(770030180);
                long color7 = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color7;
            } else if (selectedOptionName.length() == 0) {
                composer2.startReplaceGroup(770032624);
                long color8 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
                val4 = color8;
            } else {
                composer2.startReplaceGroup(770034505);
                long color9 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color9;
            }
            long val5 = val4;
            long sp = TextUnitKt.getSp(13);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier8 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, modifier8, val5, null, sp, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, body_style, composer2, 24576, 24960, 110568);
            item3 = Modifier.Companion;
            byte sizeDp4 = 8;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item3, ComposeUnits.dp((float) sizeDp4)), composer2, 6);
            Painter painter2 = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            long val6;
            if (flag) {
                composer2.startReplaceGroup(770048203);
                long color10 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val6 = color10;
            } else {
                composer2.startReplaceGroup(770049188);
                long color11 = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val6 = color11;
            }
            long val7 = val6;
            item3 = Modifier.Companion;
            byte sizeDp5 = 10;
            boolean matched6 = false;
            item3 = ComposeLayout.size((Modifier) item3, ComposeUnits.dp((float) sizeDp5));
            matched6 = composer2.changed(state6);
            Object cachedIconMod = composer2.rememberedValue();
            if (!matched6 && cachedIconMod != Composer.Companion.getEmpty()) {
                item4 = cachedIconMod;
            } else {
                Modifier modifier9 = (Modifier) item3;
                item4 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> RouteSelectorWidget.resolveStateHolder(state6, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item3 = modifier9;
                Function1 callback2 = (Function1) item4;
                composer2.updateRememberedValue(callback2);
                item4 = callback2;
            }
            Modifier modifier10 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item3, (Function1) item4);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter2, "Select route", modifier10, val7, composer2, 48 | Painter.$stable, 0);
            composer2.endNode();
            boolean isUiState = isUiState((MutableState) obj);
            cachedValue6 = composer2.rememberedValue();
            if (cachedValue6 == Composer.Companion.getEmpty()) {
                boolean matched7 = isUiState;
                final androidx.compose.runtime.MutableState captured2 = (MutableState) obj;
                Function0 action2 = () -> RouteSelectorWidget.resolveUiStatePrimary(captured2);
                isUiState = matched7;
                composer2.updateRememberedValue(action2);
                item4 = action2;
            } else {
                item4 = cachedValue6;
            }
            item4 = (Function0) item4;
            mask = 340;
            final androidx.compose.runtime.MutableState captured3 = (MutableState) cachedValue;
            final androidx.compose.runtime.MutableState captured4 = (MutableState) obj;
            final boolean captured5 = flag;
            final androidx.compose.runtime.MutableState captured6 = (MutableState) obj;
            final androidx.compose.runtime.MutableState captured7 = (MutableState) cachedValue;
            NebulaDropdownMenu.renderSection(isUiState, (Function0) item4, FACTOR, ComposeUnits.dp((float) mask), 0L, null, ComposableLambdaKt.rememberComposableLambda(-1544301764, true, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteSelectorWidget.renderContent(list5, route, captured3, captured4, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(2061031309, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> RouteSelectorWidget.renderContent(captured5, selectedOptionName, route, list5, navController, captured6, captured7, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 14159280, 48);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured8 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteSelectorWidget.renderContentAlt(routeSettingDescriptor, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveRouteSetting(RouteOptionSetting routeOptionSetting, MutableState state) {
        routeOptionSetting.selectOptionByName("");
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(List list, RouteOptionSetting routeOptionSetting, MutableState state) {
        NamedSettingOption namedSettingOption = (NamedSettingOption) CollectionsKt.singleOrNull(list);
        if (namedSettingOption != null) {
            NamedSettingOption namedSettingOption2 = namedSettingOption;
            routeOptionSetting.selectOptionByName(namedSettingOption2.getDisplayName());
            resetUiState(state, false);
        }
        return Unit.INSTANCE;
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Unit renderContent(List list, RouteOptionSetting routeOptionSetting, MutableState state, MutableState state2, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 0;
            Object remembered = ComposeStateUtils.remember(composer, () -> new FocusRequester());
            FocusRequester focusRequester2 = (FocusRequester) remembered;
            remembered = Unit.INSTANCE;
            sizeDp = 0;
            Object remembered2 = ComposeStateUtils.remember(composer, () -> new RouteSelectorWidget.PrimaryAsyncTask(focusRequester2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer, 6);
            String text = resolveText(state);
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 8;
            Modifier modifier = ComposeLayout.paddingAll((Modifier) remembered, ComposeUnits.dp((float) sizeDp));
            remembered = text;
            Object cachedValue = composer.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                remembered2 = ((kotlin.jvm.functions.Function1) str -> RouteSelectorWidget.resolveUiState(state, (java.lang.String) str));
                remembered = text;
                Function1 callback = (Function1) remembered2;
                composer.updateRememberedValue(callback);
                remembered2 = callback;
            } else {
                remembered2 = cachedValue;
            }
            remembered2 = (Function1) remembered2;
            Modifier modifier2 = modifier;
            String text2 = "Search routes...";
            String text3 = "search";
            boolean matched = false;
            boolean matched2 = false;
            Object item = null;
            byte sizeDp2 = 0;
            Object item2 = null;
            Object item3 = null;
            FocusRequester focusRequester3 = focusRequester2;
            Object item4 = null;
            boolean matched3 = composer.changedInstance(list) | composer.changedInstance(routeOptionSetting);
            cachedValue = composer.rememberedValue();
            Object item5;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Object item6 = null;
                Object item7 = null;
                Object item8 = null;
                byte sizeDp3 = 0;
                Object item9 = null;
                boolean matched4 = false;
                boolean matched5 = false;
                String text4 = "search";
                String text5 = "Search routes...";
                Function1 callback2 = (Function1) remembered2;
                String text6 = (String) remembered;
                Function0 action = () -> RouteSelectorWidget.resolveItems(list, routeOptionSetting, state2);
                remembered = text6;
                remembered2 = callback2;
                modifier2 = modifier;
                text2 = text5;
                text3 = text4;
                matched = matched5;
                matched2 = matched4;
                item = item9;
                sizeDp2 = sizeDp3;
                item2 = item8;
                item3 = item7;
                focusRequester3 = focusRequester2;
                item4 = item6;
                composer.updateRememberedValue(action);
                item5 = action;
            }
            NebulaUiPrimitives.renderSection((String) remembered, (Function1) remembered2, modifier2, text2, text3, matched, matched2, (TextStyle) item, sizeDp2, (KeyboardOptions) item2, (VisualTransformation) item3, focusRequester3, (Function2) item4, (Function0) item5, composer, 28080, 48, 6112);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiState(state, !isUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(RouteSettingDescriptor routeSettingDescriptor, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(routeSettingDescriptor, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final void resetCounterState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    public static final DisposableEffectResult resolveDisposableEffectResult(MutableIntState intState, DisposableEffectScope disposableEffectScope) {
        Function0 action = () -> RouteSelectorWidget.resolveCounterState(intState);
        RouteRegistry.INSTANCE.registerActionCallback(action);
        return new RouteSelectorWidget.ActionEntry(action);
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveRouteSetting(RouteOptionSetting routeOptionSetting, NamedSettingOption namedSettingOption, MutableState state) {
        routeOptionSetting.selectOptionByName(namedSettingOption.getDisplayName());
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    static {
        short shortVal = 280;
        FACTOR = ComposeUnits.dp((float) shortVal);
    }

    public static final Unit renderContent(boolean flag, String str, RouteOptionSetting routeOptionSetting, List list, NavController navController, MutableState state, MutableState state2, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (!flag) {
                composer2.startReplaceGroup(-668660377);
                Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.08F), null, 2);
                byte sizeDp = 12;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                sizeDp = 8;
                Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp2 = 8;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
                Horizontal horizontal = horizontalOrVertical;
                short mask = 432;
                MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
                Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
                long color = ThemeColors.INSTANCE.error(composer2, 6);
                modifier = Modifier.Companion;
                byte sizeDp3 = 14;
                Modifier modifier4 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp3));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, color, composer2, 432 | Painter.$stable, 0);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                color = ThemeColors.INSTANCE.error(composer2, 6);
                long sp = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("This saved route no longer exists or has the wrong type.", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-667710475);
                composer2.endReplaceGroup();
            }
            byte sizeDp4 = ((str.length() == 0) ? (byte) 1 : (byte) 0);
            boolean changed = composer2.changedInstance(routeOptionSetting);
            Object obj = composer2.rememberedValue();
            Object item2;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                Function0 action = () -> RouteSelectorWidget.resolveRouteSetting(routeOptionSetting, state);
                composer2.updateRememberedValue(action);
                item2 = action;
            }
            NebulaDropdownMenu.renderSection((Function0) item2, null, ((sizeDp4) != 0), null, ComposableLambdaKt.rememberComposableLambda(-1175486808, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteSelectorWidget.renderContent(str, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 10);
            if (list.isEmpty()) {
                composer2.startReplaceGroup(-667108331);
                String text = StringsKt.isBlank(resolveText(state2)) ? "No compatible routes" : "No routes match \"" + StringsKt.trim(resolveText(state2)).toString() + "\"";
                TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                long sp2 = TextUnitKt.getSp(12);
                item2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp5 = 12;
                float dpSize2 = ComposeUnits.dp((float) sizeDp5);
                sizeDp5 = 10;
                Modifier modifier5 = ComposeLayout.paddingHV((Modifier) item2, dpSize2, ComposeUnits.dp((float) sizeDp5));
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier5, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style2, composer2, 24624, 0, 131048);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-666662830);
                Iterable iterable = list;
                for (Object item : iterable) {
                    obj = (NamedSettingOption) item;
                    boolean matched = Objects.equals(((NamedSettingOption) obj).getDisplayName(), str);
                    boolean matched2 = composer2.changedInstance(routeOptionSetting) | composer2.changedInstance(obj);
                    Object cachedValue = composer2.rememberedValue();
                    if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                        item2 = cachedValue;
                    } else {
                        final NamedSettingOption captured9 = (NamedSettingOption) obj;
                        Function0 action2 = () -> RouteSelectorWidget.resolveRouteSetting(routeOptionSetting, captured9, state);
                        composer2.updateRememberedValue(action2);
                        item2 = action2;
                    }
                    final NamedSettingOption captured10 = (NamedSettingOption) obj;
                    NebulaDropdownMenu.renderSection((Function0) item2, null, matched, null, ComposableLambdaKt.rememberComposableLambda(-1209264789, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteSelectorWidget.renderContent(captured10, str, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 10);
                }
                composer2.endReplaceGroup();
            }
            item2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp4 = 1;
            boolean matched3 = false;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height((Modifier) item2, ComposeUnits.dp((float) sizeDp4)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            matched3 = composer2.changedInstance(navController);
            changed = false;
            item2 = ComposeStateUtils.remember(composer2, matched3, () -> (Function0) (() -> RouteSelectorWidget.resolveRoutes(navController, state)));
            NebulaDropdownMenu.renderSection((Function0) item2, null, false, null, RouteSelectorWidget.OpenRoutesEditorButton.INSTANCE.getComposableLambda(), composer2, 24576, 14);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit resolveCounterState(MutableIntState intState) {
        resetCounterState(intState, resolveCount(intState) + 1);
        return Unit.INSTANCE;
    }

    public static final Unit resolveRoutes(NavController navController, MutableState state) {
        resetUiState(state, false);
        navController.replaceRoot("routes");
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        resetUiStateAlt(state, str);
        return Unit.INSTANCE;
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiState(state);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        public final MutableState primaryUiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!RouteSelectorWidget.isUiStatePrimary(this.uiState)) {
                        RouteSelectorWidget.processUiState(this.primaryUiState, "");
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(MutableState uiState2, MutableState primaryUiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteSelectorWidget.AsyncTask(this.uiState, this.primaryUiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((RouteSelectorWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class ActionEntry implements DisposableEffectResult {

        public final Function0 actionCallback;

        public ActionEntry(Function0 actionCallback2) {
            this.actionCallback = actionCallback2;
        }

        @Override
        public void dispose() {
            RouteRegistry.INSTANCE.removeActionCallback(this.actionCallback);
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusRequester focusRequester;

        public PrimaryAsyncTask(FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new RouteSelectorWidget.PrimaryAsyncTask(this.focusRequester, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((RouteSelectorWidget.PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

   public final static class OpenRoutesEditorButton {
      public static final RouteSelectorWidget.OpenRoutesEditorButton INSTANCE = new RouteSelectorWidget.OpenRoutesEditorButton();
      public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(-817692257, false, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> RouteSelectorWidget.OpenRoutesEditorButton.renderContent((androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableLambda() {
         return composableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(RowScope rowScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Painter painter = ComposeImageResources.rememberIconPainter("map-plus", composer, 6);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 15;
            Modifier modifier = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier, color, composer, 432 | Painter.$stable, 0);
            Companion = Modifier.Companion;
            byte sizeDp2 = 8;
            SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp2)), composer, 6);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.primary(composer, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "Open Routes Editor", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

}
