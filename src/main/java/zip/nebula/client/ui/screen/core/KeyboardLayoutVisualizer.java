package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindConflictSummary;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.KeyboardInteractionState;
import zip.nebula.client.ui.widget.input.KeyboardLayoutBuilder;
import zip.nebula.client.ui.widget.input.KeyboardLayoutStandard;
import zip.nebula.client.ui.widget.input.KeycapNotchedShape;
import zip.nebula.client.ui.widget.input.KeycapRoundedShape;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.VirtualKeyCap;
import zip.nebula.client.ui.widget.input.VirtualKeyShape;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class KeyboardLayoutVisualizer {

    public static final float FACTOR;

    public static final long TIMESTAMP = ColorKt.Color(4281908728L);

    public static final String TEXT = Util.getPlatform() == OS.WINDOWS ? "W" : "M";

    private static final float resolveFactor(float floatVal) {
        float amount = 0.7F;
        return ComposeUnits.dp(floatVal * amount + 0.0F);
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final void renderSection(KeyboardLayoutStandard keyboardLayoutStandard, Map map, List list, KeyboardInteractionState keyboardInteractionState, Map map2, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1148810435);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(keyboardLayoutStandard.ordinal()) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(keyboardInteractionState) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= ((idx & 32768) == 0 ? composer2.changed(map2) : composer2.changedInstance(map2)) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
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
            List keycapsForLayout = KeyboardLayoutBuilder.INSTANCE.getKeycapsForLayout(keyboardLayoutStandard);
            BoxWithConstraintsKt.BoxWithConstraints(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), null, false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(-1273790803, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> KeyboardLayoutVisualizer.renderContent(list, map, keyboardInteractionState, map2, callback, keycapsForLayout, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3072, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeyboardLayoutVisualizer.renderContent(keyboardLayoutStandard, map, list, keyboardInteractionState, map2, callback, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(VirtualKeyCap virtualKeyCap, float floatVal, KeybindConflictSummary keybindConflictSummary, KeyboardInteractionState keyboardInteractionState, Map map, Function0 action, Modifier modifier, float floatVal2, int idx, int index, Composer composer, int changed) {
        renderSection(virtualKeyCap, floatVal, keybindConflictSummary, keyboardInteractionState, map, action, modifier, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback, VirtualKeyCap virtualKeyCap) {
        callback.invoke(virtualKeyCap.getKey());
        return Unit.INSTANCE;
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(getFactor(state));
        return Unit.INSTANCE;
    }

    private static final Shape resolveShape(VirtualKeyCap virtualKeyCap, float floatVal, float floatVal2) {
        return switch(virtualKeyCap.getKeyShape()) {
            case IsoEnter ->
                (Shape) (new KeycapNotchedShape(floatVal, floatVal2, null));
            case MouseLeft ->
                {
                    float amount = resolveFactor(floatVal);
                    float amount2 = 0.3F;
                    float dpSize = ComposeUnits.dp(floatVal2 * amount2 + 0.0F);
                    amount2 = 0.75F;
                    float dpSize2 = ComposeUnits.dp(floatVal2 * amount2 + 0.0F);
                    amount2 = 0.75F;
                    yield new KeycapRoundedShape(amount, dpSize, dpSize2, ComposeUnits.dp(floatVal2 * amount2 + 0.0F), null);
                }
            case MouseRight ->
                {
                    float amount3 = 0.3F;
                    float dpSize3 = ComposeUnits.dp(floatVal2 * amount3 + 0.0F);
                    float amount4 = resolveFactor(floatVal);
                    amount3 = 0.75F;
                    float dpSize4 = ComposeUnits.dp(floatVal2 * amount3 + 0.0F);
                    amount3 = 0.75F;
                    yield new KeycapRoundedShape(dpSize3, amount4, dpSize4, ComposeUnits.dp(floatVal2 * amount3 + 0.0F), null);
                }
            case Key ->
                (Shape) ComposeGraphics.roundedCornerShape(floatVal2);
            case Pill ->
                (Shape) RoundedCornerShapeKt.RoundedCornerShape(50);
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public static final DisposableEffectResult createDisposableEffectResult(Map map, VirtualKeyCap virtualKeyCap, DisposableEffectScope disposableEffectScope) {
        return new KeyboardLayoutVisualizer.StateData(map, virtualKeyCap);
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(List list, Map map, KeyboardInteractionState keyboardInteractionState, Map map2, Function1 callback, List list2, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxWithConstraintsScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            float amount2 = 25.75F;
            float amount3 = ComposeUnits.dpUnbox((Dp) ComparisonsKt.minOf(ComposeUnits.dpBox(ComposeUnits.dp(amount / amount2 + 0.0F)), ComposeUnits.dpBox(FACTOR)));
            float amount4 = 0.11F;
            amount = ComposeUnits.dp(amount3 * amount4 + 0.0F);
            Modifier modifier = boxWithConstraintsScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
            float amount5 = 0.35F;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(amount3 * amount5 + 0.0F));
            byte sizeDp = 0;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Modifier Companion = Modifier.Companion;
            float amount6 = 25.75F;
            boolean flag = false;
            float dpSize = ComposeUnits.dp(amount3 * amount6 + 0.0F);
            amount6 = 6.25F;
            flag = false;
            Modifier modifier3 = ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp(amount3 * amount6 + 0.0F));
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            flag = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
            Composer composer4 = composer;
            renderSection(amount3, amount, composer, 0);
            composer.startReplaceGroup(-1895291979);
            Iterable iterable = list2;
            for (Object item : iterable) {
                VirtualKeyCap virtualKeyCap = (VirtualKeyCap) item;
                composer4.startMovableGroup(883119244, virtualKeyCap.getKey());
                VirtualKeyCap virtualKeyCap2 = virtualKeyCap;
                dpSize = amount3;
                KeybindConflictSummary keybindConflictSummary = (KeybindConflictSummary) map.get(virtualKeyCap.getKey());
                KeyboardInteractionState keyboardInteractionState2 = keyboardInteractionState;
                Map map3 = map2;
                boolean matched = composer4.changed(callback) | composer4.changedInstance(virtualKeyCap);
                byte sizeDp3 = 0;
                Object obj = composer4.rememberedValue();
                Object item2;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    KeybindConflictSummary keybindConflictSummary2 = keybindConflictSummary;
                    Function0 action = () -> KeyboardLayoutVisualizer.resolveTransformCallback(callback, virtualKeyCap);
                    virtualKeyCap2 = virtualKeyCap;
                    dpSize = amount3;
                    keybindConflictSummary = keybindConflictSummary2;
                    keyboardInteractionState2 = keyboardInteractionState;
                    map3 = map2;
                    composer4.updateRememberedValue(action);
                    item2 = action;
                }
                item2 = (Function0) item2;
                Modifier Companion2 = Modifier.Companion;
                float columnOffset = virtualKeyCap.getColumnOffset();
                sizeDp3 = 0;
                float dpSize2 = ComposeUnits.dp(amount3 * columnOffset + 0.0F);
                sizeDp3 = 2;
                float dpSize3 = ComposeUnits.dp(amount / (float) sizeDp3 + 0.0F);
                byte sizeDp4 = 0;
                float dpSize4 = ComposeUnits.dp(dpSize2 + dpSize3 + 0.0F);
                float rowOffset = virtualKeyCap.getRowOffset();
                sizeDp4 = 0;
                dpSize2 = ComposeUnits.dp(amount3 * rowOffset + 0.0F);
                sizeDp4 = 2;
                float dpSize5 = ComposeUnits.dp(amount / (float) sizeDp4 + 0.0F);
                Companion2 = ComposeLayout.offsetDp(Companion2, dpSize4, ComposeUnits.dp(dpSize2 + dpSize5 + 0.0F));
                float widthUnits = virtualKeyCap.getWidthUnits();
                dpSize2 = ComposeUnits.dp(amount3 * widthUnits + 0.0F);
                dpSize4 = ComposeUnits.dp(dpSize2 - amount + 0.0F);
                float heightUnits = virtualKeyCap.getHeightUnits();
                dpSize2 = ComposeUnits.dp(amount3 * heightUnits + 0.0F);
                renderSection(virtualKeyCap2, dpSize, keybindConflictSummary, keyboardInteractionState2, map3, (Function0) item2, ComposeLayout.sizeWH(Companion2, dpSize4, ComposeUnits.dp(dpSize2 - amount + 0.0F)), 0.0F, composer4, VirtualKeyCap.STABILITY_FLAGS, 128);
                composer4.endMovableGroup();
            }
            composer4.endReplaceGroup();
            composer.endNode();
            if (!list.isEmpty()) {
                composer.startReplaceGroup(191807844);
                renderSection(list, amount3, amount, map, keyboardInteractionState, map2, callback, composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(191906827);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void renderSection(List list, float floatVal, float floatVal2, Map map, KeyboardInteractionState keyboardInteractionState, Map map2, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1193046970);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= ((idx & 4096) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(keyboardInteractionState) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= ((idx & 262144) == 0 ? composer2.changed(map2) : composer2.changedInstance(map2)) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(callback) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            Object obj = composer2.rememberedValue();
            short mask = 0;
            Object item3;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item3 = obj;
            } else {
                Iterable iterable = list;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    Key key = (Key) item;
                    list2.add(new VirtualKeyCap(key, 0.0F, 0.0F, new Keybind(key, 0, 2, null).getText()));
                }
                List list3 = (List) list2;
                composer2.updateRememberedValue(list3);
                item3 = list3;
            }
            List list4 = (List) item3;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(floatVal2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 384;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Composer composer4 = composer2;
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp = 6;
            NebulaUiPrimitives.renderSection("Other keys", ComposeLayout.paddingLTRB(Companion2, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 11), composer2, 54, 0);
            composer2.startReplaceGroup(-519843444);
            Iterable iterable2 = list4;
            for (Object item2 : iterable2) {
                VirtualKeyCap virtualKeyCap = (VirtualKeyCap) item2;
                composer4.startMovableGroup(242160499, virtualKeyCap.getKey());
                item3 = virtualKeyCap;
                float amount = floatVal;
                KeybindConflictSummary keybindConflictSummary = (KeybindConflictSummary) map.get(virtualKeyCap.getKey());
                KeyboardInteractionState keyboardInteractionState2 = keyboardInteractionState;
                Map map3 = map2;
                boolean matched = (index & 3670016) == 1048576 | composer2.changedInstance(virtualKeyCap);
                Object cachedValue = composer4.rememberedValue();
                Object item4;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item4 = cachedValue;
                } else {
                    KeybindConflictSummary keybindConflictSummary2 = keybindConflictSummary;
                    Function0 action = () -> KeyboardLayoutVisualizer.resolveTransformCallbackPrimary(callback, virtualKeyCap);
                    item3 = virtualKeyCap;
                    amount = floatVal;
                    keybindConflictSummary = keybindConflictSummary2;
                    keyboardInteractionState2 = keyboardInteractionState;
                    map3 = map2;
                    composer4.updateRememberedValue(action);
                    item4 = action;
                }
                item4 = (Function0) item4;
                Modifier Companion3 = Modifier.Companion;
                Companion3 = ComposeLayout.height(Companion3, ComposeUnits.dp(floatVal - floatVal2 + 0.0F));
                float amount2 = 1.5F;
                Companion3 = ComposeLayout.widthIn(Companion3, ComposeUnits.dp(floatVal * amount2 + 0.0F), 0.0F, 2);
                byte sizeDp2 = 8;
                matched = false;
                renderSection((VirtualKeyCap) item3, amount, keybindConflictSummary, keyboardInteractionState2, map3, (Function0) item4, Companion3, ComposeUnits.dp((float) sizeDp2), composer4, 12582912 | VirtualKeyCap.STABILITY_FLAGS | 112 & index | 7168 & index >> 3 | 57344 & index >> 3, 0);
                composer4.endMovableGroup();
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeyboardLayoutVisualizer.renderContent(list, floatVal, floatVal2, map, keyboardInteractionState, map2, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(List list, float floatVal, float floatVal2, Map map, KeyboardInteractionState keyboardInteractionState, Map map2, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(list, floatVal, floatVal2, map, keyboardInteractionState, map2, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackPrimary(Function1 callback, VirtualKeyCap virtualKeyCap) {
        callback.invoke(virtualKeyCap.getKey());
        return Unit.INSTANCE;
    }

    static {
        byte byteVal = 44;
        FACTOR = ComposeUnits.dp((float) byteVal);
    }

    public static final Unit renderContent(BoxScope boxScope, KeybindConflictSummary keybindConflictSummary, float floatVal, VirtualKeyShape virtualKeyShape, int idx, Composer composer, int changed) {
        renderSection(boxScope, keybindConflictSummary, floatVal, virtualKeyShape, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(KeyboardLayoutStandard keyboardLayoutStandard, Map map, List list, KeyboardInteractionState keyboardInteractionState, Map map2, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(keyboardLayoutStandard, map, list, keyboardInteractionState, map2, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveLookupMap(Map map, VirtualKeyCap virtualKeyCap, LayoutCoordinates layoutCoordinates) {
        map.put(virtualKeyCap.getKey(), ComposeUiReflectBridge.LayoutCoordinatesKt_boundsInWindow$default(layoutCoordinates, false, 1, null));
        return Unit.INSTANCE;
    }

    private static final void renderSection(BoxScope boxScope, KeybindConflictSummary keybindConflictSummary, float floatVal, VirtualKeyShape virtualKeyShape, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1392005895);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(boxScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(keybindConflictSummary) : composer2.changedInstance(keybindConflictSummary)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(virtualKeyShape.ordinal()) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            long sp = TextUnitKt.getSp(floatVal * 0.21F);
            float amount = 0.08F;
            float dpSize = ComposeUnits.dp(floatVal * amount + 0.0F);
            boolean flag = virtualKeyShape == VirtualKeyShape.MouseLeft || virtualKeyShape == VirtualKeyShape.MouseRight;
            Alignment alignment = flag ? Alignment.Companion.getBottomStart() : Alignment.Companion.getTopStart();
            Alignment alignment2 = flag ? Alignment.Companion.getBottomEnd() : Alignment.Companion.getTopEnd();
            StringBuilder sb = new StringBuilder();
            if ((keybindConflictSummary.getCombinedModifierMask() & 2) != 0) {
                sb.append('C');
            }
            if ((keybindConflictSummary.getCombinedModifierMask() & 4) != 0) {
                sb.append('A');
            }
            if ((keybindConflictSummary.getCombinedModifierMask() & 1) != 0) {
                sb.append('S');
            }
            if ((keybindConflictSummary.getCombinedModifierMask() & 8) != 0) {
                sb.append(TEXT);
            }
            String str = sb.toString();
            if (str.length() > 0) {
                composer2.startReplaceGroup(1339277260);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long val = rememberUiValue(composer2, 0);
                long sp2 = TextUnitKt.getSp(0.5);
                Modifier modifier = boxScope.align(Modifier.Companion, alignment);
                byte sizeDp = 1;
                float dpSize2 = ComposeUnits.dp((float) sizeDp);
                Modifier modifier2 = ComposeLayout.paddingHV(modifier, ComposeUnits.dp(dpSize + dpSize2 + 0.0F), dpSize);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier2, val, null, sp, null, null, null, sp2, null, null, sp, 0, false, 1, 0, null, body_medium_style, composer2, 100663296, 24576, 112360);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1339666651);
                composer2.endReplaceGroup();
            }
            if (keybindConflictSummary.getEntries().size() > 1) {
                composer2.startReplaceGroup(1339721428);
                String text = String.valueOf(keybindConflictSummary.getEntries().size());
                TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
                Modifier modifier3 = boxScope.align(Modifier.Companion, alignment2);
                byte sizeDp2 = 1;
                float dpSize3 = ComposeUnits.dp((float) sizeDp2);
                Modifier modifier4 = ComposeLayout.paddingHV(modifier3, ComposeUnits.dp(dpSize + dpSize3 + 0.0F), dpSize);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier4, color, null, sp, null, null, null, 0L, null, null, sp, 0, false, 1, 0, null, body_medium_style2, composer2, 0, 24576, 112616);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1340103131);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeyboardLayoutVisualizer.renderContent(boxScope, keybindConflictSummary, floatVal, virtualKeyShape, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final long rememberUiValue(Composer composer, int idx) {
        return ComposeGraphicsReflectBridge.ColorKt_luminance_8_81llA(ThemeColors.INSTANCE.background(composer, 6)) > 0.5F ? ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(TIMESTAMP, ComposeGraphics.colorBlack(), 0.35F) : TIMESTAMP;
    }

    public static final Unit renderContent(float floatVal, float floatVal2, int idx, Composer composer, int changed) {
        renderSection(floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    private static final void renderSection(float floatVal, float floatVal2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-881756007);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(floatVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = 0.8F;
            byte sizeDp = 0;
            float dpSize = ComposeUnits.dp(floatVal * amount + 0.0F);
            float amount2 = 1.0F;
            boolean flag = false;
            float dpSize2 = ComposeUnits.dp(floatVal * amount2 + 0.0F);
            flag = (index & 14) == 4;
            byte sizeDp2 = 0;
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> new KeycapRoundedShape(dpSize, dpSize, dpSize2, dpSize2, null));
            KeycapRoundedShape keycapRoundedShape2 = (KeycapRoundedShape) remembered;
            remembered = Modifier.Companion;
            float amount3 = 23.5F;
            sizeDp2 = 0;
            float dpSize3 = ComposeUnits.dp(floatVal * amount3 + 0.0F);
            sizeDp2 = 2;
            float dpSize4 = ComposeUnits.dp(floatVal2 / (float) sizeDp2 + 0.0F);
            byte sizeDp3 = 0;
            float dpSize5 = ComposeUnits.dp(dpSize3 + dpSize4 + 0.0F);
            float amount4 = 1.25F;
            sizeDp3 = 0;
            float dpSize6 = ComposeUnits.dp(floatVal * amount4 + 0.0F);
            sizeDp3 = 2;
            float dpSize7 = ComposeUnits.dp(floatVal2 / (float) sizeDp3 + 0.0F);
            remembered = ComposeLayout.offsetDp((Modifier) remembered, dpSize5, ComposeUnits.dp(dpSize6 + dpSize7 + 0.0F));
            float amount5 = 2.25F;
            float dpSize8 = ComposeUnits.dp(floatVal * amount5 + 0.0F);
            dpSize5 = ComposeUnits.dp(dpSize8 - floatVal2 + 0.0F);
            float amount6 = 3.75F;
            float dpSize9 = ComposeUnits.dp(floatVal * amount6 + 0.0F);
            remembered = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.sizeWH((Modifier) remembered, dpSize5, ComposeUnits.dp(dpSize9 - floatVal2 + 0.0F)), keycapRoundedShape2), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2);
            sizeDp = 1;
            flag = false;
            BoxKt.Box(ComposeGraphics.border((Modifier) remembered, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), keycapRoundedShape2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeyboardLayoutVisualizer.renderContent(floatVal, floatVal2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderSection(VirtualKeyCap virtualKeyCap, float floatVal, KeybindConflictSummary keybindConflictSummary, KeyboardInteractionState keyboardInteractionState, Map map, Function0 action, Modifier modifier, float floatVal2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1084554586);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(virtualKeyCap) : composer2.changedInstance(virtualKeyCap)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(keybindConflictSummary) : composer2.changedInstance(keybindConflictSummary)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(keyboardInteractionState) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= ((idx & 32768) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(action) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(floatVal2) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 128) != 0) {
                byte sizeDp = 2;
                floatVal2 = ComposeUnits.dp((float) sizeDp);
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
            long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
            long color4 = ThemeColors.INSTANCE.error(composer2, 6);
            if (keybindConflictSummary == null) {
                composer2.startReplaceGroup(1073792407);
                composer2.endReplaceGroup();
                item = null;
            } else if (keybindConflictSummary.hasUnmodifiedBind()) {
                composer2.startReplaceGroup(1420112780);
                composer2.endReplaceGroup();
                item = ComposeGraphics.colorBox(color3);
            } else {
                composer2.startReplaceGroup(1420113527);
                long val = rememberUiValue(composer2, 0);
                composer2.endReplaceGroup();
                item = ComposeGraphics.colorBox(val);
            }
            Color color = (Color) item;
            boolean flag = Objects.equals(keyboardInteractionState.getSelectedKey(), virtualKeyCap.getKey());
            boolean matched = Objects.equals(keyboardInteractionState.getHoveredKey(), virtualKeyCap.getKey());
            boolean matched2 = Objects.equals(keyboardInteractionState.getSecondaryModifierKey(), virtualKeyCap.getKey());
            boolean matched3 = Objects.equals(keyboardInteractionState.getPrimaryModifierKey(), virtualKeyCap.getKey()) || keyboardInteractionState.isRecordingBind() && isStateHolder(state);
            HotmValidationSeverity hotmValidationSeverity = keybindConflictSummary != null ? keybindConflictSummary.getConflictLevel() : null;
            if (hotmValidationSeverity == null) {
                composer2.startReplaceGroup(1074122402);
                composer2.endReplaceGroup();
                item = null;
            } else {
                composer2.startReplaceGroup(1074122403);
                long val2 = KeybindConflictBanner.resolveConflictColor(hotmValidationSeverity, composer2, 0);
                composer2.endReplaceGroup();
                item = ComposeGraphics.colorBox(val2);
            }
            Color color2 = (Color) item;
            boolean matched4 = keyboardInteractionState.getPressedKeys() != null && !keyboardInteractionState.getPressedKeys().contains(virtualKeyCap.getKey());
            long val3;
            if (matched2) {
                composer2.startReplaceGroup(1420128792);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorWithAlpha(color4, 0.3F);
            } else if (matched3) {
                composer2.startReplaceGroup(1420130392);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorWithAlpha(color3, 0.3F);
            } else if (color == null) {
                if (!isStateHolder(state) && !flag) {
                    composer2.startReplaceGroup(1420137625);
                    long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                    composer2.endReplaceGroup();
                    val3 = color5;
                } else {
                    composer2.startReplaceGroup(1420135736);
                    long color6 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                    composer2.endReplaceGroup();
                    val3 = color6;
                }
            } else {
                composer2.startReplaceGroup(1420132095);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(color), !isStateHolder(state) && !flag ? 0.16F : 0.26F);
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            long val4;
            if (matched2) {
                composer2.startReplaceGroup(1420141420);
                composer2.endReplaceGroup();
                val4 = color4;
            } else if (flag || matched || matched3) {
                composer2.startReplaceGroup(1420143116);
                composer2.endReplaceGroup();
                val4 = color3;
            } else if (color2 != null) {
                composer2.startReplaceGroup(1420144366);
                composer2.endReplaceGroup();
                val4 = ComposeGraphics.colorUnbox(color2);
            } else if (color != null) {
                composer2.startReplaceGroup(1420145720);
                composer2.endReplaceGroup();
                val4 = ComposeGraphics.colorWithAlpha(ComposeGraphics.colorUnbox(color), 0.5F);
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(1420147352);
                composer2.endReplaceGroup();
                val4 = ComposeGraphics.colorWithAlpha(color3, 0.4F);
            } else {
                composer2.startReplaceGroup(1420148973);
                long color7 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color7;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val4, null, null, null, composer2, 0, 14);
            long val5;
            if (color == null && !isStateHolder(state) && !flag) {
                composer2.startReplaceGroup(1420153747);
                long color8 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val5 = color8;
            } else {
                composer2.startReplaceGroup(1420152817);
                long color9 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val5 = color9;
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val5, null, null, null, composer2, 0, 14);
            androidx.compose.runtime.State state5 = AnimateAsStateKt.animateFloatAsState(matched4 ? 0.3F : 1.0F, null, 0.0F, null, null, composer2, 0, 30);
            float amount;
            if (!flag && !matched && !matched3 && !matched2 && color2 == null) {
                byte sizeDp2 = 1;
                amount = ComposeUnits.dp((float) sizeDp2);
            } else {
                double value = 1.5;
                amount = ComposeUnits.dp((float) value + 0.0F);
            }
            float amount2 = amount;
            float amount3 = 0.16F;
            boolean matched5 = false;
            float dpSize = ComposeUnits.dp(floatVal * amount3 + 0.0F);
            matched5 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(virtualKeyCap)) | (index & 112) == 32;
            boolean matched6 = false;
            item = ComposeStateUtils.remember(composer2, matched5, () -> resolveShape(virtualKeyCap, floatVal, dpSize));
            Shape shape2 = (Shape) item;
            matched6 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(virtualKeyCap);
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp3 = 0;
            if (!matched6 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                label365: if (virtualKeyCap.isModifierKey()) {
                    String text = virtualKeyCap.getKey().getDisplayName().getString();
                    item = text.length() <= 2 ? text : null;
                    if (item != null) {
                        item = ((String) item).toUpperCase(Locale.ROOT);
                        if (item != null) {
                            break label365;
                        }
                    }
                    item = virtualKeyCap.getPrimaryLabel();
                } else {
                    item = virtualKeyCap.getPrimaryLabel();
                }
                String str = (String) item;
                composer2.updateRememberedValue(str);
                item = str;
            }
            String text2 = (String) item;
            Key key = virtualKeyCap.getKey();
            matched6 = ((index & 57344) == 16384 || (index & 32768) != 0 && composer2.changedInstance(map)) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(virtualKeyCap));
            Object cachedValue2 = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item2;
            if (!matched6 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Key key2 = key;
                item2 = ((kotlin.jvm.functions.Function1) disposableEffectScope -> KeyboardLayoutVisualizer.createDisposableEffectResult(map, virtualKeyCap, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                key = key2;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            EffectsKt.DisposableEffect(key, (Function1) item2, composer2, 0);
            Modifier modifier2 = modifier;
            matched6 = composer2.changed(state5);
            Object cachedValue3 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (!matched6 && cachedValue3 != Composer.Companion.getEmpty()) {
                item2 = cachedValue3;
            } else {
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> KeyboardLayoutVisualizer.resolveStateHolder(state5, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                modifier2 = modifier;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            Modifier modifier3 = GraphicsLayerModifierKt.graphicsLayer(modifier2, (Function1) item2);
            matched6 = ((index & 57344) == 16384 || (index & 32768) != 0 && composer2.changedInstance(map)) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(virtualKeyCap));
            Object cachedValue4 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (!matched6 && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                Modifier modifier4 = modifier3;
                item2 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> KeyboardLayoutVisualizer.resolveLookupMap(map, virtualKeyCap, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                modifier3 = modifier4;
                Function1 callback3 = (Function1) item2;
                composer2.updateRememberedValue(callback3);
                item2 = callback3;
            }
            Modifier modifier5 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border(ComposeGraphics.backgroundDefault(ClipKt.clip(OnGloballyPositionedModifierKt.onGloballyPositioned(modifier3, (Function1) item2), shape2), resolveTimestampPrimary(state2), null, 2), amount2, resolveTimestamp(state3), shape2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp3 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched7 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched7);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier5);
            int index2 = 6 | 112 & sizeDp3 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier7 = switch(virtualKeyCap.getKeyShape()) {
                case IsoEnter ->
                    {
                        Modifier modifier8 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                        float amount4 = 0.89F;
                        yield ComposeLayout.height(modifier8, ComposeUnits.dp(floatVal * amount4 + 0.0F));
                    }
                case MouseLeft, MouseRight ->
                    {
                        Modifier modifier9 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                        float amount5 = 0.3F;
                        yield ComposeLayout.paddingLTRB(modifier9, 0.0F, ComposeUnits.dp(floatVal * amount5 + 0.0F), 0.0F, 0.0F, 13);
                    }
                default ->
                    boxScope.matchParentSize(Modifier.Companion);
            };
            float amount6 = virtualKeyCap.getWidthUnits() < 0.9F ? 0.22F : (text2.length() == 1 ? 0.33F : 0.27F);
            Modifier modifier10 = ComposeLayout.paddingHVDefault(modifier7, floatVal2, 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp4 = 48;
            boolean matched8 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched8);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier10);
            if (virtualKeyCap.getSecondaryLabel() != null) {
                composer2.startReplaceGroup(369499849);
                Painter painter = ComposeImageResources.rememberIconPainter(virtualKeyCap.getSecondaryLabel(), composer2, 0);
                String primaryLabel = virtualKeyCap.getPrimaryLabel();
                long val6 = resolveTimestampSecondary(state4);
                Modifier Companion = Modifier.Companion;
                float amount7 = 0.32F;
                Modifier modifier12 = ComposeLayout.size(Companion, ComposeUnits.dp(floatVal * amount7 + 0.0F));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, primaryLabel, modifier12, val6, composer2, Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else if (text2.length() > 0) {
                composer2.startReplaceGroup(369795372);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long val7 = resolveTimestampSecondary(state4);
                long sp = TextUnitKt.getSp(floatVal * amount6);
                long sp2 = TextUnitKt.getSp(floatVal * 0.36F);
                int index3 = ComposeGraphics.textOverflowClip();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, null, val7, null, sp, null, null, null, 0L, null, null, sp2, index3, false, 1, 0, null, body_medium_style, composer2, 0, 28032, 100330);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(370182128);
                composer2.endReplaceGroup();
            }
            label298: {
                composer2.endNode();
                if (keybindConflictSummary != null) {
                    byte sizeDp5 = 26;
                    if (ComposeUnits.dpCompare(floatVal, ComposeUnits.dp((float) sizeDp5)) >= 0 && virtualKeyCap.getWidthUnits() >= 0.8F) {
                        composer2.startReplaceGroup(-272802503);
                        renderSection(boxScope, keybindConflictSummary, floatVal, virtualKeyCap.getKeyShape(), composer2, 14 & index2 | 112 & index >> 3 | 896 & index << 3);
                        composer2.endReplaceGroup();
                        break label298;
                    }
                }
                composer2.startReplaceGroup(-272743882);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            final float captured3 = floatVal2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeyboardLayoutVisualizer.renderContent(virtualKeyCap, floatVal, keybindConflictSummary, keyboardInteractionState, map, action, captured2, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    

    public static final class StateData implements DisposableEffectResult {

        public final Map lookupMap;

        public final VirtualKeyCap clientClass;

        public StateData(Map lookupMap2, VirtualKeyCap clientClass2) {
            this.lookupMap = lookupMap2;
            this.clientClass = clientClass2;
        }

        @Override
        public void dispose() {
            this.lookupMap.remove(this.clientClass.getKey());
        }
    }
}
