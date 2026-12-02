package zip.nebula.client.ui.widget.surface;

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
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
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
import kotlin.jvm.functions.Function4;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.AnimatedGlowBorder;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class BreakScreenCardUi {

    public static final float THRESHOLD = ComposeUnits.dp(12.0F);

    private BreakScreenCardUi() {
    }

    private static String formatCountdown(long totalSeconds) {
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%02d:%02d", minutes, seconds);
    }

    public static Brush buildGlowBorderBrush(long accentColor, boolean finished, State glowAlphaState) {
        float alpha = finished ? 1.0F : KotlinReflectBridge.unboxFloat(glowAlphaState.getValue());
        return KotlinReflectBridge.newSynthetic(
            SolidColor.class,
            "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
            ComposeGraphics.colorWithAlpha(accentColor, alpha),
            null
        );
    }

    public static ContentTransform buildDigitContentTransform(AnimatedContentTransitionScope transitionScope) {
        return AnimatedContentKt.togetherWith(
            ComposeUiReflectBridge.EnterExitTransitionKt_slideInVertically$default(
                null,
                (Function1) num -> -KotlinReflectBridge.unboxInt(num),
                1,
                null
            ).plus(ComposeInteraction.fadeIn(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2)),
            ComposeUiReflectBridge.EnterExitTransitionKt_slideOutVertically$default(
                null,
                (Function1) num -> KotlinReflectBridge.unboxInt(num),
                1,
                null
            ).plus(ComposeInteraction.fadeOut(ComposeInteraction.tween(150, 0, null, 6), 0.0F, 2))
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderScreenCard(
        String title,
        String subtitle,
        Instant resumeInstant,
        long totalSeconds,
        String footerText,
        TransitionState transitionState,
        String stopButtonLabel,
        Function0 onResume,
        Function0 onStop,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(1705769772);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(title) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(subtitle) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(resumeInstant) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(totalSeconds) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(footerText) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            boolean tsChanged = (idx & 262144) == 0
                ? composer2.changed(transitionState)
                : composer2.changedInstance(transitionState);
            index |= tsChanged ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changed(stopButtonLabel) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(onResume) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(onStop) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            MutableState nowState = (MutableState) ComposeStateUtils.remember(
                composer2, () -> ComposeStateUtils.mutableStateOf(Clock.System.INSTANCE.now())
            );
            Function2 tickerEffect = (Function2) ComposeStateUtils.remember(
                composer2, () -> new ClockTickerCoroutine(nowState, null)
            );
            EffectsKt.LaunchedEffect(Unit.INSTANCE, tickerEffect, composer2, 6);

            long remainingSeconds = RangesKt.coerceAtLeast(
                KotlinStdlib.durationInWholeSeconds(
                    KotlinStdlib.instantMinus(resumeInstant, (Instant) nowState.getValue())
                ),
                0L
            );
            float progress = totalSeconds > 0L ? (float) remainingSeconds / (float) totalSeconds : 0.0F;
            boolean finished = remainingSeconds <= 0L;

            boolean autoResumeDeps = composer2.changed(finished) | (index & 29360128) == 8388608;
            Function2 autoResumeEffect = (Function2) ComposeStateUtils.remember(
                composer2, autoResumeDeps, () -> new AutoResumeCoroutine(finished, onResume, null)
            );
            EffectsKt.LaunchedEffect(finished, autoResumeEffect, composer2, 0);

            State glowAlphaState = InfiniteTransitionKt.animateFloat(
                InfiniteTransitionKt.rememberInfiniteTransition("breathing", composer2, 6, 0),
                0.3F,
                0.7F,
                ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(
                    ComposeInteraction.tween(1500, 0, EasingKt.getFastOutSlowInEasing(), 2),
                    RepeatMode.Reverse,
                    0L,
                    4,
                    null
                ),
                "glowAlpha",
                composer2,
                25008 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9,
                0
            );
            State cardScaleState = AnimateAsStateKt.animateFloatAsState(
                finished ? 1.02F : 1.0F,
                ComposeInteraction.tween(300, 0, EasingKt.getFastOutSlowInEasing(), 2),
                0.0F, "cardScale", null, composer2, 3072, 20
            );
            long accentColor = ComposeGraphicsReflectBridge.ColorKt_lerp_jxsXWHM(
                ThemeColors.INSTANCE.primary(composer2, 6),
                ThemeColors.INSTANCE.secondary(composer2, 6),
                progress
            );

            Modifier rootMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), rootMod
            );

            Modifier cardWidthMod = ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(400.0F));
            boolean brushDepsChanged = composer2.changed(accentColor)
                | composer2.changed(finished)
                | composer2.changed(glowAlphaState);
            Object cachedBrushFn = composer2.rememberedValue();
            if (brushDepsChanged || cachedBrushFn == Composer.Companion.getEmpty()) {
                Function0 brushFn = () -> buildGlowBorderBrush(accentColor, finished, glowAlphaState);
                composer2.updateRememberedValue(brushFn);
                cachedBrushFn = brushFn;
            }
            Modifier glowMod = AnimatedGlowBorder.renderGlowBorder(
                cardWidthMod,
                transitionState,
                (Function0) cachedBrushFn,
                null,
                ComposeUnits.dp(2.0F),
                0.0F,
                ComposeUnits.dp(8.0F),
                0.0F,
                THRESHOLD,
                800,
                null,
                composer2,
                907567110 | TransitionState.$stable << 3 | 112 & index >> 12,
                0,
                596
            );

            boolean scaleChanged = composer2.changed(cardScaleState);
            Object cachedScaleLayer = composer2.rememberedValue();
            if (scaleChanged || cachedScaleLayer == Composer.Companion.getEmpty()) {
                Function1 scaleLayerFn = layerScope -> {
                    GraphicsLayerScope scope = (GraphicsLayerScope) layerScope;
                    float scale = KotlinReflectBridge.unboxFloat(cardScaleState.getValue());
                    scope.setScaleX(scale);
                    scope.setScaleY(scale);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(scaleLayerFn);
                cachedScaleLayer = scaleLayerFn;
            }
            BlurContainers.frostedPanel(
                GraphicsLayerModifierKt.graphicsLayer(glowMod, (Function1) cachedScaleLayer),
                THRESHOLD,
                ThemeColors.INSTANCE.surface(composer2, 6),
                24.0F,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    -1137988102,
                    true,
                    (Function3) (boxScope, composer, number) -> renderCardInnerContent(
                        title, onResume, stopButtonLabel, onStop, footerText,
                        progress, accentColor, finished, remainingSeconds, subtitle, totalSeconds,
                        (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                199728,
                16
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderScreenCard(
                    title, subtitle, resumeInstant, totalSeconds, footerText,
                    transitionState, stopButtonLabel, onResume, onStop,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit renderCardInnerContent(
        String title,
        Function0 onResume,
        String stopButtonLabel,
        Function0 onStop,
        String footerText,
        float progress,
        long accentColor,
        boolean finished,
        long remainingSeconds,
        String subtitle,
        long totalSeconds,
        BoxScope boxScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier colMod = ComposeLayout.paddingAll(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(28.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(14.0F)),
                Alignment.Companion.getCenterHorizontally(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, colMod);

            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                title,
                null,
                ThemeColors.INSTANCE.onBackground(composer, 6),
                null,
                TextUnitKt.getSp(24),
                null,
                FontWeight.Companion.getSemiBold(),
                null, 0L, null, null, TextUnitKt.getSp(30), 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                composer, 1597440, 48, 128938
            );

            Modifier ringBoxMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(160.0F));
            ComposeLayoutHelpers.beginLayoutNode(
                composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), ringBoxMod
            );
            renderProgressRing(progress, accentColor, finished, composer, 0);
            renderAnimatedCountdownText(remainingSeconds, accentColor, composer, 0);
            composer.endNode();

            MeasurePolicy infoColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)),
                Alignment.Companion.getCenterHorizontally(),
                composer,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, infoColPolicy, Modifier.Companion);
            int centerAlign = ComposeGraphics.textAlignCenter();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                subtitle, null, ThemeColors.INSTANCE.onSurface(composer, 6),
                null, 0L, null, null, null, 0L, null, ComposeGraphics.textAlignBox(centerAlign),
                0L, 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer, 0, 0, 130042
            );
            String elapsedLabel = "Disconnected for " + formatCountdown(totalSeconds - remainingSeconds);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                elapsedLabel,
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.7F),
                null, TextUnitKt.getSp(12), null, null, null, 0L, null, null,
                TextUnitKt.getSp(16), 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 48, 129002
            );
            composer.endNode();

            NebulaUiPrimitives.renderSection(
                "Resume Macro", onResume,
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(180.0F)),
                null, ButtonStyleVariant.Primary, false, composer, 24966, 40
            );
            NebulaUiPrimitives.renderSection(
                stopButtonLabel, onStop,
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(180.0F)),
                null, ButtonStyleVariant.Danger, false, composer, 24960, 40
            );

            String resolvedFooter = footerText != null ? footerText : "Unknown";
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                resolvedFooter,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.45F),
                null, TextUnitKt.getSp(11), null, null, null, 0L, null,
                ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()),
                TextUnitKt.getSp(14), 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24624, 48, 127976
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderProgressRing(
        float progress,
        long accentColor,
        boolean finished,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(180230577);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(progress) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(accentColor) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(finished) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            State animatedProgress = AnimateAsStateKt.animateFloatAsState(
                progress, ComposeInteraction.tween(300, 0, EasingKt.getFastOutSlowInEasing(), 2),
                0.0F, "progress", null, composer2, 3072 | 14 & index, 20
            );
            State strokeDpState = AnimateAsStateKt.animateFloatAsState(
                finished ? 6.0F : 4.0F, ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2),
                0.0F, "stroke", null, composer2, 3072, 20
            );
            State arcAlphaState = AnimateAsStateKt.animateFloatAsState(
                finished ? 1.0F : 0.85F, ComposeInteraction.tween(200, 0, EasingKt.getFastOutSlowInEasing(), 2),
                0.0F, "alpha", null, composer2, 3072, 20
            );
            float sweepAngle = 360.0F * KotlinReflectBridge.unboxFloat(animatedProgress.getValue());
            Modifier canvasMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean drawDeps = composer2.changed(strokeDpState)
                | (index & 112) == 32
                | composer2.changed(sweepAngle)
                | composer2.changed(arcAlphaState);
            Function1 drawFn = (Function1) ComposeStateUtils.remember(
                composer2,
                drawDeps,
                () -> (Function1) (drawScope -> drawRingCanvas(
                    accentColor, sweepAngle, strokeDpState, arcAlphaState, (DrawScope) drawScope
                ))
            );
            CanvasKt.Canvas(canvasMod, drawFn, composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderProgressRing(
                    progress, accentColor, finished,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit drawRingCanvas(
        long accentColor,
        float sweepAngle,
        State strokeDpState,
        State arcAlphaState,
        DrawScope drawScope
    ) {
        float strokePx = ComposeGraphics.drawScopeToPx(
            drawScope, ComposeUnits.dp(KotlinReflectBridge.unboxFloat(strokeDpState.getValue()))
        );
        long halfStrokeBits = (long) Float.floatToRawIntBits(strokePx / 2.0F);
        long arcTopLeft = ComposeUnits.offset(halfStrokeBits << 32 | halfStrokeBits & 0xFFFFFFFFL);
        long rawSize = ComposeGraphics.drawScopeSize(drawScope);
        float canvasW = Float.intBitsToFloat((int) (rawSize >> 32));
        float canvasH = Float.intBitsToFloat((int) (rawSize & 0xFFFFFFFFL));
        long arcSize = ComposeUnits.sizeRaw(
            ((long) Float.floatToRawIntBits(canvasW - strokePx)) << 32
                | ((long) Float.floatToRawIntBits(canvasH - strokePx)) & 0xFFFFFFFFL
        );
        Stroke stroke = KotlinReflectBridge.newSynthetic(
            Stroke.class,
            "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            strokePx, 0.0F, ComposeGraphics.strokeCapRound(), 0, null, 26, null
        );
        drawRingCenterGlow(drawScope, accentColor, rawSize, canvasW, canvasH, strokePx);
        ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(
            drawScope, ComposeGraphics.colorWithAlpha(accentColor, 0.15F),
            -90.0F, 360.0F, false, arcTopLeft, arcSize, 0.0F, stroke, null, 0, 832, null
        );
        if (sweepAngle > 0.0F) {
            float arcAlpha = KotlinReflectBridge.unboxFloat(arcAlphaState.getValue());
            ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(
                drawScope, ComposeGraphics.colorWithAlpha(accentColor, arcAlpha),
                -90.0F, sweepAngle, false, arcTopLeft, arcSize, 0.0F, stroke, null, 0, 832, null
            );
        }
        return Unit.INSTANCE;
    }

    private static void drawRingCenterGlow(
        DrawScope drawScope,
        long accentColor,
        long rawSize,
        float canvasW,
        float canvasH,
        float strokePx
    ) {
        long centerOffset = ComposeUnits.offset(
            ((long) Float.floatToRawIntBits(canvasW / 2.0F)) << 32
                | ((long) Float.floatToRawIntBits(canvasH / 2.0F)) & 0xFFFFFFFFL
        );
        float innerRadius = (ComposeTextUnitReflectBridge.Size_getMinDimension_impl(rawSize) - strokePx) / 2.0F
            - strokePx;
        Color[] glowStops = new Color[] {
            ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(accentColor, 0.04F)),
            ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(accentColor, 0.01F)),
            ComposeGraphics.colorBox(ComposeGraphics.colorTransparent())
        };
        ComposeGraphicsReflectBridge.DrawScope_drawCircle_V9BoPsw$default(
            drawScope,
            ComposeGraphicsReflectBridge.Brush$Companion_radialGradient_P_Vx_Ks$default(
                Brush.Companion, CollectionsKt.listOf(glowStops), centerOffset, innerRadius, 0, 8, null
            ),
            innerRadius, centerOffset, 0.0F, null, null, 0, 120, null
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderAnimatedCountdownText(
        long remainingSeconds,
        long textColor,
        Composer composer2,
        int idx
    ) {
        composer2 = composer2.startRestartGroup(1040791207);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(remainingSeconds) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(textColor) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            String formatted = formatCountdown(remainingSeconds);
            long fontSize = remainingSeconds >= 3600L ? TextUnitKt.getSp(28) : TextUnitKt.getSp(42);
            TextStyle digitStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getMONO_STYLE(),
                0L, fontSize, FontWeight.Companion.getBold(),
                null, null, null, null, 0L, null, null, null, 0L, null, null, null,
                0, 0, 0L, null, null, null, 0, 0, null, 16777209, null
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getCenter(), Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            Composer loopComposer = composer2;
            composer2.startReplaceGroup(-1282687409);

            for (int i = 0; i < formatted.length(); i++) {
                char ch = formatted.charAt(i);
                if (ch == ':') {
                    loopComposer.startReplaceGroup(1753527657);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        ":", null, textColor, null, 0L, null, null, null, 0L, null, null, 0L,
                        0, false, 0, 0, null, digitStyle, loopComposer, 6 | 896 & index << 3, 0, 131066
                    );
                    loopComposer.endReplaceGroup();
                } else {
                    loopComposer.startReplaceGroup(1753616658);
                    Object cachedTransform = loopComposer.rememberedValue();
                    if (cachedTransform == Composer.Companion.getEmpty()) {
                        Function1 transformFn = scope -> buildDigitContentTransform(
                            (AnimatedContentTransitionScope) scope
                        );
                        loopComposer.updateRememberedValue(transformFn);
                        cachedTransform = transformFn;
                    }
                    AnimatedContentKt.AnimatedContent(
                        Character.valueOf(ch),
                        null,
                        (Function1) cachedTransform,
                        null,
                        "digit",
                        null,
                        (Function4) ComposableLambdaKt.rememberComposableLambda(
                            -1854769631,
                            true,
                            (Function4) (scope, character, composer, number) -> renderSingleDigit(
                                textColor, digitStyle, (AnimatedContentScope) scope,
                                ((Character) character).charValue(),
                                (Composer) composer, ((Number) number).intValue()
                            ),
                            loopComposer,
                            54
                        ),
                        loopComposer,
                        1597824,
                        42
                    );
                    loopComposer.endReplaceGroup();
                }
            }
            loopComposer.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderAnimatedCountdownText(
                    remainingSeconds, textColor,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit renderSingleDigit(
        long textColor,
        TextStyle digitStyle,
        AnimatedContentScope scope,
        char ch,
        Composer composer,
        int idx
    ) {
        int index = idx;
        if ((idx & 48) == 0) {
            index = idx | (composer.changed(ch) ? 32 : 16);
        }
        if (composer.shouldExecute((index & 145) != 144, index & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                String.valueOf(ch), null, textColor, null, 0L, null, null, null, 0L, null, null, 0L,
                0, false, 0, 0, null, digitStyle, composer, 0, 0, 131066
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class AutoResumeCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final boolean active;
        public final Function0 actionCallback;

        public AutoResumeCoroutine(boolean active, Function0 actionCallback, Continuation continuation) {
            super(2, continuation);
            this.active = active;
            this.actionCallback = actionCallback;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!this.active) {
                        return Unit.INSTANCE;
                    }
                    long delay = DurationKt.toDuration(400, DurationUnit.MILLISECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(delay, this) == coroutineSuspended) {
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
        public Continuation create(Object obj, Continuation continuation) {
            return new AutoResumeCoroutine(this.active, this.actionCallback, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((AutoResumeCoroutine) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class ClockTickerCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final MutableState mutableState;

        public ClockTickerCoroutine(MutableState mutableState, Continuation continuation) {
            super(2, continuation);
            this.mutableState = mutableState;
        }

        @Override
        public Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    this.mutableState.setValue(Clock.System.INSTANCE.now());
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                long oneSecond = DurationKt.toDuration(1, DurationUnit.SECONDS);
                this.label = 1;
                if (KotlinStdlib.delayDuration(oneSecond, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                this.mutableState.setValue(Clock.System.INSTANCE.now());
            }
        }

        @Override
        public Continuation create(Object obj, Continuation continuation) {
            return new ClockTickerCoroutine(this.mutableState, continuation);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return ((ClockTickerCoroutine) this.create((CoroutineScope) obj, (Continuation) obj2))
                .invokeSuspend(Unit.INSTANCE);
        }
    }
}
