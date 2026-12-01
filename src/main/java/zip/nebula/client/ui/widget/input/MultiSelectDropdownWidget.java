package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.ImageKt;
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
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.FlowLayoutKt;
import androidx.compose.foundation.layout.FlowRowScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.text.BasicTextFieldKt;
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
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.IntrinsicMeasureScope;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextMeasurerHelperKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.ui.compose.runtime.MultiSelectSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.AssetImageLoader;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
public final class MultiSelectDropdownWidget {

    public static final float FACTOR;

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final float PRIMARY_FACTOR;

    public static final float SECONDARY_FACTOR;

    public static final float ALTERNATE_FACTOR;

    public static final float FALLBACK_FACTOR;

    public static final Regex MATCH_PATTERN = new Regex("\\d+|\\D+");

    public static final Comparator ENTRY_COMPARATOR = (str, str2) -> MultiSelectDropdownWidget.parseCount((java.lang.String) str, (java.lang.String) str2);

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Comparable resolveComparable(String str) {
        return str.length();
    }

    public static final Unit resolveTransformCallback(Function1 callback, int idx) {
        callback.invoke(idx);
        return Unit.INSTANCE;
    }

    private static final void renderSection(Modifier modifier, float floatVal, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1095522278);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 2) != 0) {
                floatVal = SECONDARY_FACTOR;
            }
            boolean flag = (index & 112) == 32;
            int index2 = 0;
            final float capturedFloatVal = floatVal;
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> new MultiSelectDropdownWidget.LayoutMeasurePolicy(capturedFloatVal));
            MeasurePolicy measurePolicy = (MeasurePolicy) remembered;
            index2 = 14 & index >> 6 | 112 & index << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            block.invoke(composer2, 14 & index3 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            final float captured2 = floatVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentAlt(captured1, captured2, block, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContent(String str, boolean flag, List list, Function0 action, boolean flag2, int idx, int index, Composer composer, int changed) {
        renderSection(str, flag, list, action, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final void renderSection(String[] strs, Set set, List list, Function1 callback, Function1 callback2, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        boolean flag = false;
        composer2 = composer2.startRestartGroup(-1796133550);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(strs) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(set) : composer2.changedInstance(set)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback2) ? 16384 : 8192;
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
            boolean matched = strs.length > 12;
            boolean matched2 = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(""));
            MutableState state2 = (MutableState) remembered;
            String str = resolveTextAlt(state2);
            boolean matched3 = composer2.changed(str) | composer2.changed(strs);
            Object cachedValue = composer2.rememberedValue();
            int index2 = 0;
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                remembered = cachedValue;
            } else {
                Iterable indices = ArraysKt.getIndices(strs);
                Collection list2 = new ArrayList();
                for (Object item : indices) {
                    int index3 = ((Number) item).intValue();
                    if (StringsKt.isBlank(resolveTextAlt(state2)) || StringsKt.contains(resolveText(strs[index3]), StringsKt.trim(resolveTextAlt(state2)).toString(), true)) {
                        list2.add(item);
                    }
                }
                List list3 = (List) list2;
                if (matched) {
                    remembered = list3;
                    Comparator comparator = ENTRY_COMPARATOR;
                    remembered = CollectionsKt.sortedWith((Iterable) remembered, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            Comparator cmpEntryComparator2 = (comparator);
            int cmpIdx = ((Number) _cmpA1).intValue();
            Comparator cmpComparator = cmpEntryComparator2;
            String cmpStr = MultiSelectDropdownWidget.resolveTextPrimary((strs)[cmpIdx]);
            cmpIdx = ((Number) _cmpB1).intValue();
            String cmpStr2 = cmpStr;
            String cmpStr3 = MultiSelectDropdownWidget.resolveTextPrimary((strs)[cmpIdx]);
            return cmpComparator.compare(cmpStr2, cmpStr3);
        }));
                } else {
                    remembered = list3;
                }
                List list4 = (List) remembered;
                composer2.updateRememberedValue(list4);
                remembered = list4;
            }
            List list5;
            label134: {
                list5 = (List) remembered;
                if (!list5.isEmpty()) {
                    Iterable iterable = list5;
                    boolean matched4;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched4 = true;
                    } else {
                        Iterator it = iterable.iterator();
                        matched4 = true;
                        while (it.hasNext()) {
                            cachedValue = it.next();
                            index2 = ((Number) cachedValue).intValue();
                            if (!set.contains(index2)) {
                                matched4 = false;
                                break;
                            }
                        }
                    }
                    if (matched4) {
                        flag = true;
                        break label134;
                    }
                }
                flag = false;
            }
            matched2 = flag;
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            final java.util.List captured3 = list5;
            final boolean captured4 = matched2;
            RouteDropdownMenu.renderPanel(modifier, ComposableLambdaKt.rememberComposableLambda(2034928152, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MultiSelectDropdownWidget.renderContent(captured3, matched, set, captured4, callback2, state2, scrollState, strs, list, callback, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | 14 & index >> 15, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured5 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContent(strs, set, list, callback, callback2, captured5, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Set resolveItemSet(int idx, Set set) {
        return set.contains(idx) ? SetsKt.minus(set, Integer.valueOf(idx)) : SetsKt.plus(set, Integer.valueOf(idx));
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Unit renderContent(List list, boolean flag, Set set, boolean flag2, Function1 callback, MutableState state, ScrollState scrollState, String[] strs, List list2, Function1 callback2, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 8;
            byte sizeDp2 = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index = 112 & mask << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index3 = 14 & index2 >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (flag) {
                composer2.startReplaceGroup(-1172332170);
                String text = resolveTextAlt(state);
                Object remembered = ComposeStateUtils.remember(composer2, () -> ((kotlin.jvm.functions.Function1) str -> MultiSelectDropdownWidget.resolveUiState(state, (java.lang.String) str)));
                remembered = (Function1) remembered;
                Modifier Companion = Modifier.Companion;
                short mask2 = 260;
                renderSectionAlt(text, (Function1) remembered, ComposeLayout.width(Companion, ComposeUnits.dp((float) mask2)), composer2, 432, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1172132282);
                composer2.endReplaceGroup();
            }
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            String text2 = set.size() + " selected";
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050);
            String text3 = flag2 ? "Uncheck all" : "Check all";
            String text4 = flag2 ? "square-slash" : "check";
            boolean matched = !list.isEmpty();
            boolean matched2 = composer2.changedInstance(list) | composer2.changed(callback);
            Object remembered2 = ComposeStateUtils.remember(composer2, matched2, () -> (Function0) (() -> MultiSelectDropdownWidget.resolveItems(list, callback)));
            RouteDropdownMenu.renderPanel(text3, text4, matched, (Function0) remembered2, false, composer2, 0, 16);
            composer2.endNode();
            if (list.isEmpty()) {
                composer2.startReplaceGroup(-917525049);
                String text5 = "No options match \"" + StringsKt.trim(resolveTextAlt(state)).toString() + "\"";
                TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                long sp2 = TextUnitKt.getSp(13);
                Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp3 = 18;
                Modifier modifier4 = ComposeLayout.paddingHVDefault(modifier3, 0.0F, ComposeUnits.dp((float) sizeDp3), 1);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text5, modifier4, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style2, composer2, 24624, 0, 131048);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-917137828);
                modifier = ComposeLayout.heightIn(Modifier.Companion, 0.0F, FALLBACK_FACTOR, 1);
                sizeDp2 = 6;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched3 = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched3);
                int index4 = 112 & sizeDp2 << 3;
                int index5 = 896 & index4 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier);
                index3 = 6 | 112 & sizeDp2 >> 6;
                BoxScope boxScope = BoxScopeInstance.INSTANCE;
                Modifier modifier6 = ComposeLayout.verticalScroll(RouteDropdownMenu.renderPanel(Modifier.Companion, scrollState, composer2, 6), scrollState, false, null, false, 14);
                float amount;
                if (scrollState.getMaxValue() > 0) {
                    byte sizeDp4 = 12;
                    amount = ComposeUnits.dp((float) sizeDp4);
                } else {
                    byte sizeDp5 = 0;
                    amount = ComposeUnits.dp((float) sizeDp5);
                }
                renderSection(ComposeLayout.paddingLTRB(modifier6, 0.0F, 0.0F, amount, 0.0F, 11), 0.0F, ComposableLambdaKt.rememberComposableLambda(233765251, true, ((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentSecondary(list, strs, set, list2, callback2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 2);
                byte sizeDp6 = 0;
                ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, ComposeUnits.dp((float) sizeDp6), composer2, 196608 | 14 & index3, 14);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void renderSection(String str, boolean flag, List list, Function0 action, boolean flag2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1418241966);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                flag2 = false;
            }
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = (HypixelEntityData) obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            boolean matched = (index & 14) == 4;
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                String text = resolveText(str);
                composer2.updateRememberedValue(text);
                item = text;
            }
            String text2 = (String) item;
            if (list.isEmpty()) {
                composer2.startReplaceGroup(-1252721429);
                composer2.endReplaceGroup();
                item = null;
            } else {
                composer2.startReplaceGroup(-1425883244);
                item = str;
                List list2 = list;
                boolean matched2 = (index & 14) == 4;
                Object cachedValue2 = composer2.rememberedValue();
                Object item2;
                if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                    item2 = cachedValue2;
                } else {
                    item = (HypixelEntityData) HypixelEntityData.COMPANION.getPresetsById().get(str);
                    Class classVal = item != null ? ((HypixelEntityData)(item)).getEntity() : null;
                    item = str;
                    list2 = list;
                    composer2.updateRememberedValue(classVal);
                    item2 = classVal;
                }
                obj = AssetImageLoader.renderPanel((String) item, list2, (Class) item2, 0, composer2, 14 & index | 112 & index >> 3, 8);
                composer2.endReplaceGroup();
                item = obj;
            }
            Painter painter = (Painter) item;
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long val;
            if (flag) {
                composer2.startReplaceGroup(-1425874747);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.12F);
            } else if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(-1425872667);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-1425870747);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F);
                composer2.endReplaceGroup();
                val = color3;
            }
            cachedValue = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-1425866716);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(color, 0.5F);
            } else if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(-1425865084);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(color, 0.3F);
            } else {
                composer2.startReplaceGroup(-1425863463);
                long color4 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            long val3;
            if (flag) {
                composer2.startReplaceGroup(-1425860104);
                composer2.endReplaceGroup();
                val3 = color;
            } else if (isStateHolderPrimary(state)) {
                composer2.startReplaceGroup(-1425858691);
                long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color5;
            } else {
                composer2.startReplaceGroup(-1425857281);
                long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color6;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            androidx.compose.runtime.State state4 = AnimateAsStateKt.animateFloatAsState(flag ? 1.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30);
            Modifier modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(Modifier.Companion.then(flag2 ? ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1) : Modifier.Companion), PRIMARY_FACTOR), CORNER_SHAPE), resolveTimestampAlternate((androidx.compose.runtime.State) cachedValue), null, 2);
            byte sizeDp = 1;
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border(modifier, ComposeUnits.dp((float) sizeDp), resolveTimestampPrimary(state2), CORNER_SHAPE), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 10;
            Modifier modifier3 = ComposeLayout.paddingHVDefault(modifier2, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 7;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (painter != null) {
                composer2.startReplaceGroup(-924825067);
                Modifier Companion = Modifier.Companion;
                byte sizeDp3 = 18;
                Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp3));
                sizeDp3 = 3;
                ImageKt.Image(painter, null, ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))), null, null, 0.0F, null, composer2, 48 | Painter.$stable, 120);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-924587700);
                composer2.endReplaceGroup();
            }
            if (flag2) {
                composer2.startReplaceGroup(-924540673);
                boolean isStateHolderPrimary = isStateHolderPrimary(state);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long val4 = resolveTimestampSecondary(state3);
                long sp = TextUnitKt.getSp(12);
                Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                MarqueeTextWidget.renderSection(text2, isStateHolderPrimary, modifier5, body_style, val4, sp, null, 0.0F, 0.0F, composer2, 196608, 448);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-924246142);
                TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                long val5 = resolveTimestampSecondary(state3);
                long sp2 = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, null, val5, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_style2, composer2, 24576, 24576, 114666);
                composer2.endReplaceGroup();
            }
            Painter painter2 = ComposeImageResources.rememberIconPainter("check", composer2, 6);
            String text3 = flag ? "Selected" : null;
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp4 = 12;
            boolean matched3 = false;
            Modifier modifier6 = ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp4));
            matched3 = composer2.changed(state4);
            Object remembered = ComposeStateUtils.remember(composer2, matched3, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> MultiSelectDropdownWidget.resolveStateHolder(state4, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));
            Modifier modifier8 = GraphicsLayerModifierKt.graphicsLayer(modifier6, (Function1) remembered);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter2, text3, modifier8, color, composer2, Painter.$stable, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured6 = flag2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContent(str, flag, list, action, captured6, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiStateAlt(state, !isUiState(state));
        return Unit.INSTANCE;
    }

    private static final String resolveText(String str2) {
        CharSequence text = KotlinStdlib.replaceChar(str2, '_', ' ', false, 4);
        char[] chs = new char[] { ' ' };
        return KotlinStringUtils.joinToString(KotlinReflectBridge.StringsKt_split$default_2(text, chs, false, 0, 6, null), " ", ((kotlin.jvm.functions.Function1) str -> MultiSelectDropdownWidget.formatCharSequence((java.lang.String) str)));
    }

    public static final Unit resolveTransformCallbackPrimary(Function1 callback, int idx) {
        callback.invoke(idx);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String[] strs, Set set, List list, Function1 callback, Function1 callback2, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(strs, set, list, callback, callback2, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(String[] strs, Set set, List list, Function1 callback, FlowRowScope flowRowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String[] strs2 = strs;
            int index = 0;
            int index2 = 0;
            for (int i = strs.length; index2 < i; index2++) {
                String str = strs2[index2];
                int index3 = index++;
                String text = str;
                boolean flag = set.contains(index3);
                List list2 = list;
                boolean matched = composer.changed(callback) | composer.changed(index3);
                Object obj = composer.rememberedValue();
                Object item;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    boolean matched2 = flag;
                    Function0 action = () -> MultiSelectDropdownWidget.resolveTransformCallback(callback, index3);
                    text = str;
                    flag = matched2;
                    list2 = list;
                    composer.updateRememberedValue(action);
                    item = action;
                }
                renderSection(text, flag, list2, (Function0) item, false, composer, 0, 16);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void renderSectionAlt(String str, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(564933253);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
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
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = FocusInteractionKt.collectIsFocusedAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (isStateHolderSecondary(state)) {
                composer2.startReplaceGroup(1734989970);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state2)) {
                composer2.startReplaceGroup(1734992055);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(1734993676);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            sizeDp = 30;
            item = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp = 6;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            sizeDp = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long val2 = resolveTimestamp(state3);
            sizeDp = 6;
            item = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, dpSize, val2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), mutableInteractionSource2, false, 2);
            sizeDp = 10;
            obj = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter painter = ComposeImageResources.rememberIconPainter("search", composer2, 6);
            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            item = Modifier.Companion;
            byte sizeDp3 = 13;
            Modifier modifier3 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier3, color4, composer2, 432 | Painter.$stable, 0);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Alignment centerStart = Alignment.Companion.getCenterStart();
            sizeDp3 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            if (str.length() == 0) {
                composer2.startReplaceGroup(-469136120);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                long sp = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Search options...", null, color5, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-468896397);
                composer2.endReplaceGroup();
            }
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777212, null);
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
            Modifier modifier6 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            BasicTextFieldKt.BasicTextField(str, callback, modifier6, false, false, textStyle, null, null, true, 0, 0, null, null, mutableInteractionSource2, solidColor, null, composer2, 100663680 | 14 & index | 112 & index, 3072, 40664);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured7 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentEntry(str, callback, captured7, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(MultiSelectSettingState multiSelectSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(multiSelectSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(String[] strs, String str, androidx.compose.runtime.State state, MutableState state2, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String text = getCount(state).length + " / " + strs.length;
            boolean flag = getCount(state).length != 0;
            CharSequence text2 = str;
            Object obj;
            if (text2.length() == 0) {
                boolean matched = flag;
                String text3 = text;
                String text4 = "None selected";
                text = text3;
                flag = matched;
                obj = text4;
            } else {
                obj = text2;
            }
            obj = (String) obj;
            boolean matched2 = getCount(state).length == 0;
            boolean isUiState = isUiState(state2);
            Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (() -> MultiSelectDropdownWidget.resolveUiState(state2)));
            RouteDropdownMenu.renderPanelAlt(text, flag, (String) obj, matched2, isUiState, (Function0) remembered, 0.0F, composer, 196608, 64);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void resetUiState(MutableState state, String str) {
        state.setValue(str);
    }

    public static final Unit renderContentAlt(Modifier modifier, float floatVal, Function2 block, int idx, int index, Composer composer, int changed) {
        renderSection(modifier, floatVal, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final String resolveTextAlt(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Set resolveItemSetAlt(Set set, Set set2) {
        Iterable iterable = set;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            Iterator it = iterable.iterator();
            flag = true;
            while (it.hasNext()) {
                Object obj = it.next();
                int idx = ((Number) obj).intValue();
                if (!set2.contains(idx)) {
                    flag = false;
                    break;
                }
            }
        }
        return flag ? SetsKt.minus(set2, set) : SetsKt.plus(set2, set);
    }

    private static final void renderSectionExtra(String[] strs, Set set, List list, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1757569458);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(strs) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(set) : composer2.changedInstance(set)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            FlowLayoutKt.FlowRow(ComposeLayout.widthIn(Modifier.Companion, 0.0F, FACTOR, 1), ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(Arrangement.INSTANCE, ALTERNATE_FACTOR, Alignment.Companion.getEnd()), ComposeLayout.spacedBy(ALTERNATE_FACTOR), null, 0, 0, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(661283443, true, ((kotlin.jvm.functions.Function3) (flowRowScope, composer, number) -> MultiSelectDropdownWidget.renderContent(strs, set, list, callback, (androidx.compose.foundation.layout.FlowRowScope) flowRowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1573302, 56);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentItem(strs, set, list, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final float getALTERNATE_FACTOR() {
        return ALTERNATE_FACTOR;
    }

    public static final Unit renderContentExtra(String[] strs, Set set, List list, Function1 callback, Function1 callback2, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            renderSection(strs, set, list, callback, callback2, null, composer, 0, 32);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(List list, Function1 callback) {
        Set set2 = CollectionsKt.toSet(list);
        callback.invoke(((kotlin.jvm.functions.Function1) set -> MultiSelectDropdownWidget.resolveItemSetAlt(set2, (java.util.Set) set)));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(List list, String[] strs, Set set, List list2, Function1 callback, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Iterable iterable = list;
            for (Object item : iterable) {
                int index = ((Number) item).intValue();
                composer.startMovableGroup(-524239929, index);
                String str = strs[index];
                boolean flag = set.contains(index);
                List list3 = list2;
                boolean matched = composer.changed(callback) | composer.changed(index);
                Object obj = composer.rememberedValue();
                Object item2;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    boolean matched2 = flag;
                    String text = str;
                    Function0 action = () -> MultiSelectDropdownWidget.resolveTransformCallbackPrimary(callback, index);
                    str = text;
                    flag = matched2;
                    list3 = list2;
                    composer.updateRememberedValue(action);
                    item2 = action;
                }
                renderSection(str, flag, list3, (Function0) item2, true, composer, 24576, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit renderContentEntry(String str, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(str, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final String resolveTextPrimary(String str) {
        return resolveText(str);
    }

    public static final Unit renderContentPrimary(MultiSelectSettingState multiSelectSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(multiSelectSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String[] strs, Set set, List list, Function1 callback, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            renderSectionExtra(strs, set, list, callback, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static {
        short shortVal = 480;
        FACTOR = ComposeUnits.dp((float) shortVal);
        short shortVal2 = 8;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) shortVal2));
        shortVal2 = (byte) 30;
        PRIMARY_FACTOR = ComposeUnits.dp((float) shortVal2);
        shortVal2 = 176;
        SECONDARY_FACTOR = ComposeUnits.dp((float) shortVal2);
        short shortVal3 = 6;
        ALTERNATE_FACTOR = ComposeUnits.dp((float) shortVal3);
        shortVal3 = 300;
        FALLBACK_FACTOR = ComposeUnits.dp((float) shortVal3);
    }

    public static final String getText(MatchResult match) {
        return match.getValue();
    }

    public static final void renderSection(MultiSelectSettingState multiSelectSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-199448475);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(multiSelectSettingState) : composer2.changedInstance(multiSelectSettingState)) ? 4 : 2);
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
            androidx.compose.runtime.State state = multiSelectSettingState.observeAsState(composer2, MultiSelectSettingState.COMPOSE_STABILITY | 14 & index);
            String[] optionLabels = multiSelectSettingState.getOptionLabels();
            List optionMetadata = multiSelectSettingState.getOptionMetadata();
            int[] count = getCount(state);
            boolean flag = composer2.changed(count);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = (ScopeUpdateScope) obj;
            } else {
                Set set = ArraysKt.toSet(getCount(state));
                composer2.updateRememberedValue(set);
                item = set;
            }
            Set set2 = (Set) item;
            flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(multiSelectSettingState);
            matched = false;
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Function1 callback2 = callback -> MultiSelectDropdownWidget.resolveTarget(multiSelectSettingState, (kotlin.jvm.functions.Function1) callback);
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            Function1 callback3 = (Function1) item;
            matched = composer2.changed(callback3);
            Object cachedValue = composer2.rememberedValue();
            boolean matched2 = false;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Function1 callback4 = number -> MultiSelectDropdownWidget.resolveTransformCallbackSecondary(callback3, ((java.lang.Number) number).intValue());
                composer2.updateRememberedValue(callback4);
                item = callback4;
            }
            Function1 callback5 = (Function1) item;
            if (rememberUiValue(optionLabels, !optionMetadata.isEmpty(), composer2, 0)) {
                composer2.startReplaceGroup(-1828753162);
                SettingRowContainer.renderSection(multiSelectSettingState.getSetting().getName(), multiSelectSettingState.getSetting().getDescription(), modifier, null, ComposableLambdaKt.rememberComposableLambda(-1885028586, true, ((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentExtra(optionLabels, set2, optionMetadata, callback5, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576 | 896 & index << 3, 8);
                composer2.endReplaceGroup();
                item = composer2.endRestartGroup();
                if (item != null) {
                    final androidx.compose.ui.Modifier captured8 = modifier;
                    ((androidx.compose.runtime.ScopeUpdateScope) item).updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContent(multiSelectSettingState, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(-1828377411);
            composer2.endReplaceGroup();
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state2);
                item = state2;
            } else {
                item = (ScopeUpdateScope) cachedValue2;
            }
            MutableState state3 = (MutableState) item;
            obj = ArraysKt.toList(getCount(state));
            matched2 = composer2.changed(obj);
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                item = (ScopeUpdateScope) cachedValue3;
            } else {
                String str = KotlinReflectBridge.ArraysKt_joinToString$default_3(getCount(state), ", ", null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> MultiSelectDropdownWidget.resolveCharSequence(optionLabels, ((java.lang.Number) number).intValue())), 30, null);
                composer2.updateRememberedValue(str);
                item = str;
            }
            String text = (String) item;
            obj = multiSelectSettingState.getSetting().getName();
            String description = multiSelectSettingState.getSetting().getDescription();
            matched2 = isUiState(state3);
            RouteDropdownMenu.renderPanel((String) obj, description, matched2, ComposableLambdaKt.rememberComposableLambda(-677940380, true, ((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentAlt(optionLabels, text, state, state3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(328982309, true, ((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentExtra(optionLabels, set2, optionMetadata, callback5, callback3, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), modifier, composer2, 27648 | 458752 & index << 12, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured9 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MultiSelectDropdownWidget.renderContentPrimary(multiSelectSettingState, captured9, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final boolean rememberUiValue(String[] strs, boolean flag, Composer composer, int idx) {
        composer.startReplaceGroup(1341551110);
        if (strs.length > 8) {
            composer.endReplaceGroup();
            return false;
        } else {
            TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer, 0, 1);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean matched = false;
            Object obj = composer.consume(localDensity);
            Density density = (Density) obj;
            List list = ArraysKt.toList(strs);
            matched = composer.changed(list) | ((idx & 112 ^ 48) > 32 && composer.changed(flag) || (idx & 48) == 32) | composer.changed(density);
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null);
                byte sizeDp = 20;
                byte sizeDp2 = 0;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                sizeDp2 = 2;
                byte sizeDp3 = 0;
                float dpSize2 = ComposeUnits.dp((float) sizeDp2);
                sizeDp3 = 0;
                float dpSize3 = ComposeUnits.dp(dpSize + dpSize2 + 0.0F);
                sizeDp2 = 7;
                sizeDp3 = 0;
                float dpSize4 = ComposeUnits.dp((float) sizeDp2);
                sizeDp3 = 0;
                float dpSize5 = ComposeUnits.dp(dpSize3 + dpSize4 + 0.0F);
                sizeDp2 = 12;
                sizeDp3 = 0;
                float dpSize6 = ComposeUnits.dp((float) sizeDp2);
                sizeDp3 = 0;
                float dpSize7 = ComposeUnits.dp(dpSize5 + dpSize6 + 0.0F);
                float amount;
                if (flag) {
                    sizeDp2 = 18;
                    sizeDp3 = 0;
                    float dpSize8 = ComposeUnits.dp((float) sizeDp2);
                    sizeDp3 = 7;
                    float dpSize9 = ComposeUnits.dp((float) sizeDp3);
                    amount = ComposeUnits.dp(dpSize8 + dpSize9 + 0.0F);
                } else {
                    sizeDp2 = 0;
                    amount = ComposeUnits.dp((float) sizeDp2);
                }
                float amount2 = amount;
                int index = 0;
                float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp(dpSize7 + amount2 + 0.0F));
                float pxValue2 = ComposeUnits.densityToPx(density, ALTERNATE_FACTOR);
                float pxValue3 = ComposeUnits.densityToPx(density, FACTOR);
                index = 0;
                index = 1;
                float amount3 = 0.0F;
                String[] strs2 = strs;
                int index2 = 0;
                for (int i = strs.length; index2 < i; index2++) {
                    String str = strs2[index2];
                    long val = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, resolveText(str), textStyle, 0, false, 0, 0L, null, null, null, false, null, 2036, null));
                    float amount4 = (float) ((int) (val >> 32)) + pxValue;
                    if (amount3 > 0.0F && amount3 + pxValue2 + amount4 > pxValue3) {
                        index++;
                        amount3 = amount4;
                    } else {
                        amount3 += amount3 > 0.0F ? pxValue2 + amount4 : amount4;
                    }
                }
                Boolean boolVal = index <= 2;
                composer.updateRememberedValue(boolVal);
                item = boolVal;
            }
            boolean matched2 = (Boolean) item;
            composer.endReplaceGroup();
            return matched2;
        }
    }

    public static final String getTextPrimary(MatchResult match) {
        return match.getValue();
    }

    public static final Unit resolveTarget(MultiSelectSettingState multiSelectSettingState, Function1 callback) {
        Set set = ArraysKt.toSet((int[]) multiSelectSettingState.getSetting().getValue());
        multiSelectSettingState.updateValue(CollectionsKt.toIntArray(CollectionsKt.sorted((Iterable) callback.invoke(set))));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        resetUiState(state, str);
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(getFactor(state));
        graphicsLayerScope.setScaleX(0.6F + 0.4F * getFactor(state));
        graphicsLayerScope.setScaleY(0.6F + 0.4F * getFactor(state));
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final CharSequence resolveCharSequence(String[] strs, int idx) {
        return resolveText(strs[idx]);
    }

    public static final Comparable resolveComparablePrimary(String str) {
        return str;
    }

    private static final void resetUiStateAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit renderContentItem(String[] strs, Set set, List list, Function1 callback, int idx, Composer composer, int changed) {
        renderSectionExtra(strs, set, list, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolderSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestampAlternate(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final CharSequence formatCharSequence(String str) {
        String text;
        if (str.length() > 0) {
            StringBuilder sb = new StringBuilder();
            char ch = str.charAt(0);
            StringBuilder stringBuilder = sb;
            byte sizeDp = 0;
            StringBuilder stringBuilder2 = stringBuilder.append(String.valueOf(ch).toUpperCase(Locale.ROOT));
            sizeDp = 1;
            text = stringBuilder2.append(str.substring(sizeDp)).toString();
        } else {
            text = str;
        }
        return text;
    }

    public static final Unit resolveTransformCallbackSecondary(Function1 callback, int idx) {
        callback.invoke(((kotlin.jvm.functions.Function1) set -> MultiSelectDropdownWidget.resolveItemSet(idx, (java.util.Set) set)));
        return Unit.INSTANCE;
    }

    private static final int[] getCount(androidx.compose.runtime.State state) {
        return (int[]) state.getValue();
    }

    public static final int parseCount(String str2, String str3) {
        Iterator it = SequencesKt.map(KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, str2, 0, 2, null), ((kotlin.jvm.functions.Function1) match -> MultiSelectDropdownWidget.getTextPrimary((kotlin.text.MatchResult) match))).iterator();
        Iterator it2 = SequencesKt.map(KotlinReflectBridge.Regex_findAll$default(MATCH_PATTERN, str3, 0, 2, null), ((kotlin.jvm.functions.Function1) match -> MultiSelectDropdownWidget.getText((kotlin.text.MatchResult) match))).iterator();
        while (it.hasNext() && it2.hasNext()) {
            String text = (String) it.next();
            String text2 = (String) it2.next();
            int idx;
            if (Character.isDigit(text.charAt(0)) && Character.isDigit(text2.charAt(0))) {
                Function1[] callbacks = new Function1[] { ((kotlin.jvm.functions.Function1) str -> MultiSelectDropdownWidget.resolveComparable((java.lang.String) str)), ((kotlin.jvm.functions.Function1) str -> MultiSelectDropdownWidget.resolveComparablePrimary((java.lang.String) str)) };
                idx = ComparisonsKt.compareValuesBy(text, text2, callbacks);
            } else {
                idx = StringsKt.compareTo(text, text2, true);
            }
            int index = idx;
            if (index != 0) {
                return index;
            }
        }
        return Boolean.compare(it.hasNext(), it2.hasNext());
    }

    public static final class LayoutMeasurePolicy extends zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter {

        public final float factor;

        public LayoutMeasurePolicy(float factor2) {
            this.factor = factor2;
        }

        public final MeasureResult measure_3p2s80s(MeasureScope measureScope, List list, long longVal) {
            int idx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, MultiSelectDropdownWidget.getALTERNATE_FACTOR());
            int index = RangesKt.coerceAtLeast((ComposeUnits.constraintsMaxWidth(longVal) + idx) / (ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, this.factor) + idx), 1);
            int index2 = (ComposeUnits.constraintsMaxWidth(longVal) - (index - 1) * idx) / index;
            Iterable iterable = list;
            int index3 = 0;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                Measurable measurable = (Measurable) item;
                list2.add(ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(longVal, index2, index2, 0, 0, 8, null)));
            }
            List list3 = (List) list2;
            int index4 = (int) Math.ceil((double) list3.size() / (double) index);
            Iterator it = list3.iterator();
            Comparable comparable;
            if (!it.hasNext()) {
                comparable = null;
            } else {
                Placeable placeable = (Placeable) it.next();
                Comparable height = placeable.getHeight();
                while (it.hasNext()) {
                    Placeable placeable2 = (Placeable) it.next();
                    Comparable height2 = placeable2.getHeight();
                    if (height.compareTo(height2) < 0) {
                        height = height2;
                    }
                }
                comparable = height;
            }
            index3 = (Integer) comparable != null ? (Integer) comparable : 0;
            int index5 = index4 == 0 ? 0 : index4 * index3 + (index4 - 1) * idx;
            final int captured10 = index3;
            return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(longVal), index5, null, ((kotlin.jvm.functions.Function1) placementScope -> MultiSelectDropdownWidget.LayoutMeasurePolicy.resolveItems(list3, index, index2, idx, captured10, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
        }

        @Override
        public int minIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.minIntrinsicWidth(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int minIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.minIntrinsicHeight(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int maxIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.maxIntrinsicWidth(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int maxIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.maxIntrinsicHeight(intrinsicMeasureScope, list, idx);
        }

        public static final Unit resolveItems(List list, int idx, int offset, int step, int cursor, PlacementScope placementScope) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Placeable placeable = (Placeable) item;
                ComposeUiReflectBridge.Placeable$PlacementScope_placeRelative$default(placementScope, placeable, index2 % idx * (offset + step), index2 / idx * (cursor + step), 0.0F, 4, null);
            }
            return Unit.INSTANCE;
        }
    }

}
