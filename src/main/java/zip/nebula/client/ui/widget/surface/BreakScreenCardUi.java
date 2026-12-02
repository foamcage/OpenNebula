package zip.nebula.client.ui.widget.surface;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.animation.core.TransitionState;
import androidx.compose.foundation.CanvasKt;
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
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.widget.core.AnimatedGlowBorder;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
public final class BreakScreenCardUi {

    public static final float THRESHOLD;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderScreenCard(String str, String str2, Instant instant, long longVal, String str3, TransitionState transitionState, String str4, Function0 action, Function0 action2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1705769772);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(instant) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(longVal) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(str3) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= ((idx & 262144) == 0 ? composer2.changed(transitionState) : composer2.changedInstance(transitionState)) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changed(str4) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(action) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(action2) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(System.INSTANCE.now()));
            MutableState state2 = (MutableState) remembered;
            remembered = Unit.INSTANCE;
            Object remembered2 = ComposeStateUtils.remember(composer2, () -> new BreakScreenCardUi.ActiveDelayedTaskCoroutine(state2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 6);
            long val = RangesKt.coerceAtLeast(KotlinStdlib.durationInWholeSeconds(KotlinStdlib.instantMinus(instant, resolveInstant(state2))), 0L);
            float amount = longVal > 0L ? (float) val / (float) longVal : 0.0F;
            boolean matched = val <= 0L;
            remembered = matched;
            boolean matched2 = composer2.changed(matched) | (index & 29360128) == 8388608;
            remembered2 = ComposeStateUtils.remember(composer2, matched2, () -> new BreakScreenCardUi.DelayedTaskCoroutine(matched, action, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 0);
            androidx.compose.runtime.State state3 = InfiniteTransitionKt.animateFloat(InfiniteTransitionKt.rememberInfiniteTransition("breathing", composer2, 6, 0), 0.3F, 0.7F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(1500, 0, EasingKt.getFastOutSlowInEasing(), 2), RepeatMode.Reverse, 0L, 4, null), "glowAlpha", composer2, 25008 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 0);
            androidx.compose.runtime.State state4 = AnimateAsStateKt.animateFloatAsState(matched ? 1.02F : 1.0F, ComposeInteraction.tween(300, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, "cardScale", null, composer2, 3072, 20);
            long color = ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(ThemeColors.INSTANCE.primary(composer2, 6), ThemeColors.INSTANCE.secondary(composer2, 6), amount);
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 54;
            boolean matched3 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            remembered = Modifier.Companion;
            short mask = 400;
            Modifier modifier3 = ComposeLayout.width((Modifier) remembered, ComposeUnits.dp((float) mask));
            float amount2 = THRESHOLD;
            byte sizeDp2 = 8;
            byte sizeDp3 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 2;
            boolean matched4 = false;
            float dpSize2 = ComposeUnits.dp((float) sizeDp3);
            remembered = modifier3;
            remembered2 = transitionState;
            matched4 = composer2.changed(color) | composer2.changed(matched) | composer2.changed(state3);
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!matched4 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Function0 action3 = () -> BreakScreenCardUi.resolveDungeonBrushCommand(color, matched, state3);
                remembered = modifier3;
                remembered2 = transitionState;
                composer2.updateRememberedValue(action3);
                item = action3;
            }
            remembered = AnimatedGlowBorder.renderGlowBorder((Modifier) remembered, (TransitionState) remembered2, (Function0) item, null, dpSize2, 0.0F, dpSize, 0.0F, amount2, 800, null, composer2, 907567110 | TransitionState.$stable << 3 | 112 & index >> 12, 0, 596);
            boolean changed = composer2.changed(state4);
            Object cachedValue2 = composer2.rememberedValue();
            if (!changed && cachedValue2 != Composer.Companion.getEmpty()) {
                remembered2 = cachedValue2;
            } else {
                Modifier modifier4 = (Modifier) remembered;
                matched4 = false;
                remembered2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> BreakScreenCardUi.handleUiState(state4, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                remembered = modifier4;
                Function1 callback = (Function1) remembered2;
                composer2.updateRememberedValue(callback);
                remembered2 = callback;
            }
            BlurContainers.frostedPanel(GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) remembered2), THRESHOLD, ThemeColors.INSTANCE.surface(composer2, 6), 24.0F, null, ComposableLambdaKt.rememberComposableLambda(-1137988102, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> BreakScreenCardUi.renderScreenCard(str, action, str4, action2, str3, amount, color, matched, val, str2, longVal, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 199728, 16);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BreakScreenCardUi.renderScreenCard(str, str2, instant, longVal, str3, transitionState, str4, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderScreenCard(float floatVal, long longVal, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(180230577);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(floatVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            androidx.compose.runtime.State state = AnimateAsStateKt.animateFloatAsState(floatVal, ComposeInteraction.tween(300, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, "progress", null, composer2, 3072 | 14 & index, 20);
            androidx.compose.runtime.State state2 = AnimateAsStateKt.animateFloatAsState(flag ? 6.0F : 4.0F, ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, "stroke", null, composer2, 3072, 20);
            androidx.compose.runtime.State state3 = AnimateAsStateKt.animateFloatAsState(flag ? 1.0F : 0.85F, ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2), 0.0F, "alpha", null, composer2, 3072, 20);
            float amount = 360.0F * resolveUiStateNow(state);
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean matched = composer2.changed(state2) | (index & 112) == 32 | composer2.changed(amount) | composer2.changed(state3);
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function1) drawScope -> BreakScreenCardUi.drawUiState(longVal, amount, state2, state3, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
            CanvasKt.Canvas(modifier, (Function1) remembered, composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BreakScreenCardUi.renderScreenCard(floatVal, longVal, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderScreenCard(long longVal, long longVal2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1040791207);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(longVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            String str = formatText(longVal);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getMONO_STYLE(), 0L, longVal >= 3600L ? TextUnitKt.getSp(28) : TextUnitKt.getSp(42), FontWeight.Companion.getBold(), null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777209, null);
            Horizontal center = Arrangement.INSTANCE.getCenter();
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(center, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(-1282687409);
            CharSequence text = str;
            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);
                if (ch == ':') {
                    composer4.startReplaceGroup(1753527657);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(":", null, longVal2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer4, 6 | 896 & index << 3, 0, 131066);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(1753616658);
                    Character character2 = ch;
                    Object obj = null;
                    Object cachedValue = composer4.rememberedValue();
                    Object item;
                    if (cachedValue == Composer.Companion.getEmpty()) {
                        Object item2 = null;
                        Character character3 = character2;
                        Function1 callback = animatedContentTransitionScope -> BreakScreenCardUi.resolveContentTransform((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                        character2 = character3;
                        obj = item2;
                        composer4.updateRememberedValue(callback);
                        item = callback;
                    } else {
                        item = cachedValue;
                    }
                    AnimatedContentKt.AnimatedContent(character2, (Modifier) obj, (Function1) item, null, "digit", null, ((kotlin.jvm.functions.Function4)(ComposableLambdaKt.rememberComposableLambda(-1854769631, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, character, composer, number) -> BreakScreenCardUi.renderScreenCardAlt(longVal2, textStyle, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, ((java.lang.Character) character).charValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer4, 54))), composer4, 1597824, 42);
                    composer4.endReplaceGroup();
                }
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BreakScreenCardUi.renderScreenCardAlt(longVal, longVal2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final String formatText(long longVal) {
        long val = longVal / (long) 3600;
        long val2 = longVal % (long) 3600 / (long) 60;
        long val3 = longVal % (long) 60;
        String str;
        if (val > 0L) {
            String text = "%d:%02d:%02d";
            Object[] objs = new Object[] { val, val2, val3 };
            str = String.format(text, objs);
        } else {
            String text2 = "%02d:%02d";
            Object[] objs2 = new Object[] { val2, val3 };
            str = String.format(text2, objs2);
        }
        return str;
    }

    private static final Instant resolveInstant(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Instant) state2.getValue();
    }

    private static final void handleMutableState(MutableState state, Instant instant) {
        state.setValue(instant);
    }

    private static final float resolveUiState(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final float resolveUiStateNow(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final float resolveUiStateSafe(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final float resolveUiStateDirect(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final androidx.compose.ui.graphics.Brush resolveDungeonBrushCommand(long longVal, boolean flag, androidx.compose.runtime.State state) {
        return KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.colorWithAlpha(longVal, flag ? 1.0F : KotlinReflectBridge.unboxFloat(state.getValue())), null);
    }

    public static final Unit handleUiState(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setScaleX(resolveUiState(state));
        graphicsLayerScope.setScaleY(resolveUiState(state));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderScreenCard(String str, Function0 action, String str2, Function0 action2, String str3, float floatVal, long longVal, boolean flag, long longVal2, String str4, long longVal3, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 28;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            byte sizeDp2 = 14;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            long sp = TextUnitKt.getSp(24);
            long sp2 = TextUnitKt.getSp(30);
            FontWeight semiBold = FontWeight.Companion.getSemiBold();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, semiBold, null, 0L, null, null, sp2, 0, false, 0, 0, null, title_style, composer, 1597440, 48, 128938);
            modifier = Modifier.Companion;
            short mask2 = 160;
            Modifier modifier4 = ComposeLayout.size(modifier, ComposeUnits.dp((float) mask2));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp3 = 54;
            short mask3 = 0;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, ((mask3) != 0));
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier4);
            renderScreenCard(floatVal, longVal, flag, composer, 0);
            renderScreenCard(longVal2, longVal, composer, 0);
            composer.endNode();
            androidx.compose.ui.Alignment.Horizontal centerHorizontally2 = Alignment.Companion.getCenterHorizontally();
            mask3 = (byte) 2;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) mask3));
            short mask4 = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, centerHorizontally2, composer, 14 & mask4 >> 3 | 112 & mask4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, Companion);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
            int index = ComposeGraphics.textAlignCenter();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str4, null, color2, null, 0L, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index), 0L, 0, false, 0, 0, null, body_style, composer, 0, 0, 130042);
            String text = "Disconnected for " + formatText(longVal3 - longVal2);
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F);
            long sp3 = TextUnitKt.getSp(12);
            long sp4 = TextUnitKt.getSp(16);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color3, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_style2, composer, 24576, 48, 129002);
            composer.endNode();
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            modifier = Modifier.Companion;
            mask3 = 180;
            Modifier modifier7 = ComposeLayout.width(modifier, ComposeUnits.dp((float) mask3));
            NebulaUiPrimitives.renderSection("Resume Macro", action, modifier7, null, Primary, false, composer, 24966, 40);
            ButtonStyleVariant Danger = ButtonStyleVariant.Danger;
            modifier = Modifier.Companion;
            mask3 = 180;
            Modifier modifier8 = ComposeLayout.width(modifier, ComposeUnits.dp((float) mask3));
            NebulaUiPrimitives.renderSection(str2, action2, modifier8, null, Danger, false, composer, 24960, 40);
            String text2 = str3;
            if (str3 == null) {
                text2 = "Unknown";
            }
            String text3 = text2;
            TextStyle body_style3 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.45F);
            long sp5 = TextUnitKt.getSp(11);
            long sp6 = TextUnitKt.getSp(14);
            int index2 = ComposeGraphics.textAlignCenter();
            Modifier modifier9 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text3, modifier9, color4, null, sp5, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index2), sp6, 0, false, 0, 0, null, body_style3, composer, 24624, 48, 127976);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderScreenCard(String str, String str2, Instant instant, long longVal, String str3, TransitionState transitionState, String str4, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
        renderScreenCard(str, str2, instant, longVal, str3, transitionState, str4, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit drawUiState(long longVal, float floatVal, androidx.compose.runtime.State state, androidx.compose.runtime.State state2, DrawScope drawScope) {
        float amount = resolveUiStateSafe(state);
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(amount + 0.0F));
        float amount2 = pxValue / (float) 2;
        float amount3 = pxValue / (float) 2;
        long val = (long) Float.floatToRawIntBits(amount2);
        long val2 = (long) Float.floatToRawIntBits(amount3);
        long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
        long val4 = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val4 >> 32);
        int index = 0;
        float amount4 = Float.intBitsToFloat(idx) - pxValue;
        long val5 = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (val5 & 4294967295L);
        float amount5 = Float.intBitsToFloat(index) - pxValue;
        val2 = (long) Float.floatToRawIntBits(amount4);
        long val6 = (long) Float.floatToRawIntBits(amount5);
        long val7 = ComposeUnits.sizeRaw(val2 << 32 | val6 & 4294967295L);
        Stroke stroke = KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", pxValue, 0.0F, ComposeGraphics.strokeCapRound(), 0, null, 26, null);
        long val8 = ComposeGraphics.drawScopeSize(drawScope);
        int index2 = (int) (val8 >> 32);
        int index3 = 0;
        float amount6 = Float.intBitsToFloat(index2) / (float) 2;
        val = ComposeGraphics.drawScopeSize(drawScope);
        index3 = (int) (val & 4294967295L);
        float amount7 = Float.intBitsToFloat(index3) / (float) 2;
        long val9 = (long) Float.floatToRawIntBits(amount6);
        long val10 = (long) Float.floatToRawIntBits(amount7);
        val5 = ComposeUnits.offset(val9 << 32 | val10 & 4294967295L);
        float amount8 = (ComposeTextUnitReflectBridge.Size_getMinDimension_impl(ComposeGraphics.drawScopeSize(drawScope)) - pxValue) / (float) 2 - pxValue;
        Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
        Color[] colors = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(longVal, 0.04F)), ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(longVal, 0.01F)), ComposeGraphics.colorBox(ComposeGraphics.colorTransparent()) };
        ComposeGraphicsReflectBridge.DrawScope_drawCircle_V9BoPsw$default(drawScope, ComposeGraphicsReflectBridge.Brush$Companion_radialGradient_P_Vx_Ks$default(Companion, CollectionsKt.listOf(colors), val5, amount8, 0, 8, null), amount8, val5, 0.0F, null, null, 0, 120, null);
        ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(drawScope, ComposeGraphics.colorWithAlpha(longVal, 0.15F), -90.0F, 360.0F, false, val3, val7, 0.0F, stroke, null, 0, 832, null);
        if (floatVal > 0.0F) {
            ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(drawScope, ComposeGraphics.colorWithAlpha(longVal, resolveUiStateDirect(state2)), -90.0F, floatVal, false, val3, val7, 0.0F, stroke, null, 0, 832, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderScreenCard(float floatVal, long longVal, boolean flag, int idx, Composer composer, int changed) {
        renderScreenCard(floatVal, longVal, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCardUi(int idx) {
        return -idx;
    }

    public static final int resolveCardUiNow(int idx) {
        return idx;
    }

    public static final ContentTransform resolveContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
        return AnimatedContentKt.togetherWith(ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(null, ((kotlin.jvm.functions.Function1) number -> BreakScreenCardUi.resolveCardUi(KotlinReflectBridge.unboxInt(number))), 1, null).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2)), ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(null, ((kotlin.jvm.functions.Function1) number -> BreakScreenCardUi.resolveCardUiNow(KotlinReflectBridge.unboxInt(number))), 1, null).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderScreenCardAlt(long longVal, TextStyle textStyle, AnimatedContentScope animatedContentScope, char ch, Composer composer, int idx) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (composer.changed(ch) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(String.valueOf(ch), null, longVal, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 0, 0, 131066);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderScreenCardAlt(long longVal, long longVal2, int idx, Composer composer, int changed) {
        renderScreenCard(longVal, longVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void handleMutableStateNow(MutableState state, Instant instant) {
        handleMutableState(state, instant);
    }

    static {
        byte byteVal = 12;
        THRESHOLD = ComposeUnits.dp((float) byteVal);
    }

    public static final class DelayedTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final boolean active;

        public final Function0 actionCallback;

        public DelayedTaskCoroutine(boolean active2, Function0 actionCallback2, Continuation continuation) {
            super(2, continuation);
            this.active = active2;
            this.actionCallback = actionCallback2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!this.active) {
                        return Unit.INSTANCE;
                    }
                    long val = DurationKt.toDuration(400, DurationUnit.MILLISECONDS);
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
            this.actionCallback.invoke();
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new BreakScreenCardUi.DelayedTaskCoroutine(this.active, this.actionCallback, continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((BreakScreenCardUi.DelayedTaskCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActiveDelayedTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState mutableState;

        public ActiveDelayedTaskCoroutine(MutableState mutableState2, Continuation continuation) {
            super(2, continuation);
            this.mutableState = mutableState2;
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    BreakScreenCardUi.handleMutableStateNow(this.mutableState, System.INSTANCE.now());
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                long val = DurationKt.toDuration(1, DurationUnit.SECONDS);
                Continuation continuation = this;
                this.label = 1;
                if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                BreakScreenCardUi.handleMutableStateNow(this.mutableState, System.INSTANCE.now());
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new BreakScreenCardUi.ActiveDelayedTaskCoroutine(this.mutableState, continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((BreakScreenCardUi.ActiveDelayedTaskCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
