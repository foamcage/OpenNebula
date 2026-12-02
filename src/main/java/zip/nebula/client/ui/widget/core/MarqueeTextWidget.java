package zip.nebula.client.ui.widget.core;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.CompositingStrategy;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnit;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class MarqueeTextWidget {

    public static final Unit resolveGraphicsLayerScope(GraphicsLayerScope graphicsLayerScope) {
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setCompositingStrategy_aDBOjCE(
            graphicsLayerScope,
            ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getOffscreen__NrFUSI(
                CompositingStrategy.Companion
            )
        );
        return Unit.INSTANCE;
    }

    public static final Unit getAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setTranslationX(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        return Unit.INSTANCE;
    }

    public static final void renderSection(
        String str,
        boolean flag,
        Modifier modifier,
        TextStyle textStyle,
        long longVal,
        long longVal2,
        FontWeight fontWeight,
        float floatVal,
        float floatVal2,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-945554873);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(textStyle) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(longVal) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(longVal2) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(fontWeight) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(floatVal) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= composer2.changed(floatVal2) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                textStyle = TextStyle.Companion.getDefault();
            }
            if ((defaultFlags & 16) != 0) {
                longVal = ComposeGraphics.colorUnspecified();
            }
            if ((defaultFlags & 32) != 0) {
                longVal2 = ComposeTextUnitReflectBridge.TextUnit$Companion_getUnspecified_XSAIIZE(TextUnit.Companion);
            }
            if ((defaultFlags & 64) != 0) {
                fontWeight = null;
            }
            if ((defaultFlags & 128) != 0) {
                floatVal = ComposeUnits.dp(16.0F);
            }
            if ((defaultFlags & 256) != 0) {
                floatVal2 = ComposeUnits.dp(32.0F);
            }
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());
            Object cachedContainerW = composer2.rememberedValue();
            if (cachedContainerW == Composer.Companion.getEmpty()) {
                cachedContainerW = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(cachedContainerW);
            }
            MutableIntState containerWidthState = (MutableIntState) cachedContainerW;
            Object cachedTextW = composer2.rememberedValue();
            if (cachedTextW == Composer.Companion.getEmpty()) {
                cachedTextW = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(cachedTextW);
            }
            MutableIntState textWidthState = (MutableIntState) cachedTextW;
            float overflowPx = (float) RangesKt.coerceAtLeast(
                resolveCount(textWidthState) - resolveCountPrimary(containerWidthState), 0
            );
            Object cachedAnim = composer2.rememberedValue();
            if (cachedAnim == Composer.Companion.getEmpty()) {
                cachedAnim = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(cachedAnim);
            }
            Animatable animatable = (Animatable) cachedAnim;
            boolean taskDirty = ((index & 112) == 32)
                | composer2.changed(overflowPx)
                | composer2.changedInstance(animatable)
                | composer2.changed(density)
                | ((index & 234881024) == 67108864);
            Object cachedTask = composer2.rememberedValue();
            Function2 asyncTask;
            if (!taskDirty && cachedTask != Composer.Companion.getEmpty()) {
                asyncTask = (Function2) cachedTask;
            } else {
                asyncTask = new AsyncTask(flag, overflowPx, animatable, density, floatVal2, null);
                composer2.updateRememberedValue(asyncTask);
            }
            EffectsKt.LaunchedEffect(flag, overflowPx, asyncTask, composer2, 14 & index >> 3);

            Object cachedContainerCb = composer2.rememberedValue();
            if (cachedContainerCb == Composer.Companion.getEmpty()) {
                cachedContainerCb = (Function1) intSize ->
                    resolveCounterStatePrimary(containerWidthState, (IntSize) intSize);
                composer2.updateRememberedValue(cachedContainerCb);
            }
            Modifier clippedMod = ClipKt.clipToBounds(
                OnRemeasuredModifierKt.onSizeChanged(modifier, (Function1) cachedContainerCb)
            );
            Object cachedOffscreenCb = composer2.rememberedValue();
            if (cachedOffscreenCb == Composer.Companion.getEmpty()) {
                cachedOffscreenCb = (Function1) scope -> resolveGraphicsLayerScope((GraphicsLayerScope) scope);
                composer2.updateRememberedValue(cachedOffscreenCb);
            }
            Modifier offscreenMod = GraphicsLayerModifierKt.graphicsLayer(clippedMod, (Function1) cachedOffscreenCb);
            boolean fadeDirty = composer2.changed(overflowPx)
                | ((index & 29360128) == 8388608)
                | composer2.changedInstance(animatable);
            Object cachedFadeCb = composer2.rememberedValue();
            Function1 fadeCb;
            if (!fadeDirty && cachedFadeCb != Composer.Companion.getEmpty()) {
                fadeCb = (Function1) cachedFadeCb;
            } else {
                final float capFadeDp = floatVal;
                fadeCb = scope -> resolveFactor(overflowPx, capFadeDp, animatable, (ContentDrawScope) scope);
                composer2.updateRememberedValue(fadeCb);
            }
            Modifier outerMod = DrawModifierKt.drawWithContent(offscreenMod, fadeCb);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, outerMod);

            Modifier wrapMod = SizeKt.wrapContentWidth(Modifier.Companion, Alignment.Companion.getStart(), true);
            Object cachedTextCb = composer2.rememberedValue();
            if (cachedTextCb == Composer.Companion.getEmpty()) {
                cachedTextCb = (Function1) intSize -> resolveCounterState(textWidthState, (IntSize) intSize);
                composer2.updateRememberedValue(cachedTextCb);
            }
            Modifier measuredTextMod = OnRemeasuredModifierKt.onSizeChanged(wrapMod, (Function1) cachedTextCb);
            boolean animInstDirty = composer2.changedInstance(animatable);
            Object cachedTranslateCb = composer2.rememberedValue();
            Function1 translateCb;
            if (!animInstDirty && cachedTranslateCb != Composer.Companion.getEmpty()) {
                translateCb = (Function1) cachedTranslateCb;
            } else {
                translateCb = scope -> getAnimatable(animatable, (GraphicsLayerScope) scope);
                composer2.updateRememberedValue(translateCb);
            }
            Modifier textMod = GraphicsLayerModifierKt.graphicsLayer(measuredTextMod, translateCb);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, textMod, longVal, null, longVal2, null, fontWeight, null, 0L, null, null, 0L,
                0, false, 1, 0, null, textStyle, composer2,
                14 & index | 896 & index >> 6 | 57344 & index >> 3 | 3670016 & index,
                27648 | 29360128 & index << 12,
                106408
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier captured2 = modifier;
            final TextStyle captured3 = textStyle;
            final long captured4 = longVal;
            final long captured5 = longVal2;
            final FontWeight captured6 = fontWeight;
            final float captured7 = floatVal;
            final float captured8 = floatVal2;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> renderContent(
                str, flag, captured2, captured3, captured4, captured5, captured6,
                captured7, captured8, idx, defaultFlags,
                (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static int resolveCount(MutableIntState intState) {
        IntState state = intState;
        return state.getIntValue();
    }

    public static final Unit renderContent(
        String str, boolean flag, Modifier modifier, TextStyle textStyle, long longVal, long longVal2,
        FontWeight fontWeight, float floatVal, float floatVal2, int idx, int index, Composer composer, int changed
    ) {
        renderSection(
            str, flag, modifier, textStyle, longVal, longVal2, fontWeight, floatVal, floatVal2,
            composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit resolveFactor(
        float overflowPx, float fadeWidthDp, Animatable animatable, ContentDrawScope contentDrawScope
    ) {
        contentDrawScope.drawContent();
        if (overflowPx <= 0.0F) {
            return Unit.INSTANCE;
        }
        long scopeSize = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        float scopeW = Float.intBitsToFloat((int) (scopeSize >> 32));
        float scopeH = Float.intBitsToFloat((int) (scopeSize & 0xFFFFFFFFL));
        float requestedFadePx = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(
            contentDrawScope, fadeWidthDp
        );
        float fadePx = RangesKt.coerceAtMost(requestedFadePx, scopeW / 2.0F);
        float animOffset = KotlinReflectBridge.unboxFloat(animatable.getValue());
        float startAlpha = RangesKt.coerceIn(-animOffset / fadePx, 0.0F, 1.0F);
        float endAlpha = RangesKt.coerceIn((overflowPx + animOffset) / fadePx, 0.0F, 1.0F);
        long maskSize = packSize(fadePx, scopeH);
        if (startAlpha > 0.0F) {
            List<Color> startColors = CollectionsKt.listOf(
                ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - startAlpha)),
                ComposeGraphics.colorBox(ComposeGraphics.colorBlack())
            );
            Brush startBrush = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(
                Brush.Companion, startColors, 0.0F, fadePx, 0, 8, null
            );
            ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
                contentDrawScope, startBrush, 0L, maskSize, 0.0F, null, null,
                ComposeGraphics.blendModeDstIn(), 58, null
            );
        }
        if (endAlpha > 0.0F) {
            List<Color> endColors = CollectionsKt.listOf(
                ComposeGraphics.colorBox(ComposeGraphics.colorBlack()),
                ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - endAlpha))
            );
            float rightStart = scopeW - fadePx;
            Brush endBrush = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(
                Brush.Companion, endColors, rightStart, scopeW, 0, 8, null
            );
            long rawX = (long) Float.floatToRawIntBits(rightStart);
            long rawY = (long) Float.floatToRawIntBits(0.0F);
            long rightTopLeft = ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL);
            ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(
                contentDrawScope, endBrush, rightTopLeft, maskSize, 0.0F, null, null,
                ComposeGraphics.blendModeDstIn(), 56, null
            );
        }
        return Unit.INSTANCE;
    }

    private static long packSize(float w, float h) {
        long rawW = (long) Float.floatToRawIntBits(w);
        long rawH = (long) Float.floatToRawIntBits(h);
        return ComposeUnits.sizeRaw(rawW << 32 | rawH & 0xFFFFFFFFL);
    }

    public static final Unit resolveCounterState(MutableIntState intState, IntSize intSize) {
        long val = ComposeUnits.intSizeUnbox(intSize);
        resetCounterStatePrimary(intState, (int) (val >> 32));
        return Unit.INSTANCE;
    }

    private static void resetCounterState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    public static final Unit resolveCounterStatePrimary(MutableIntState intState, IntSize intSize) {
        long val = ComposeUnits.intSizeUnbox(intSize);
        resetCounterState(intState, (int) (val >> 32));
        return Unit.INSTANCE;
    }

    private static void resetCounterStatePrimary(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    private static int resolveCountPrimary(MutableIntState intState) {
        IntState state = intState;
        return state.getIntValue();
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public float factor;

        public int count;

        public int label;

        public final boolean enabled;

        public final float primaryFactor;

        public final Animatable animatable;

        public final Density density;

        public final float secondaryFactor;

        public AsyncTask(
            boolean enabled2,
            float primaryFactor2,
            Animatable animatable2,
            Density density2,
            float secondaryFactor2,
            Continuation continuation
        ) {
            super(2, continuation);
            this.enabled = enabled2;
            this.primaryFactor = primaryFactor2;
            this.animatable = animatable2;
            this.density = density2;
            this.secondaryFactor = secondaryFactor2;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            float speedPx;
            int scrollMillis;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!this.enabled || this.primaryFactor <= 0.0F) {
                        AnimationSpec resetSpec = ComposeInteraction.tween(
                            250, 0, EasingKt.getFastOutSlowInEasing(), 2
                        );
                        this.label = 1;
                        if (ComposeInteraction.animateTo(
                            this.animatable, Float.valueOf(0.0F), resetSpec, null, null, 12, this
                        ) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        return Unit.INSTANCE;
                    }
                    speedPx = ComposeUnits.densityToPx(this.density, this.secondaryFactor);
                    scrollMillis = RangesKt.coerceAtLeast(
                        MathKt.roundToInt(this.primaryFactor / speedPx * 1000.0F), 300
                    );
                    this.factor = speedPx;
                    this.count = scrollMillis;
                    this.label = 2;
                    if (KotlinStdlib.delayDuration(
                        DurationKt.toDuration(400, DurationUnit.MILLISECONDS), this
                    ) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                case 2:
                case 6:
                    scrollMillis = this.count;
                    speedPx = this.factor;
                    ResultKt.throwOnFailure(obj);
                    break;
                case 3:
                    scrollMillis = this.count;
                    speedPx = this.factor;
                    ResultKt.throwOnFailure(obj);
                    if (this.pauseAtEdge(speedPx, scrollMillis, 4) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    if (this.scrollBackToStart(speedPx, scrollMillis) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    if (this.pauseAtEdge(speedPx, scrollMillis, 6) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 4:
                    scrollMillis = this.count;
                    speedPx = this.factor;
                    ResultKt.throwOnFailure(obj);
                    if (this.scrollBackToStart(speedPx, scrollMillis) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    if (this.pauseAtEdge(speedPx, scrollMillis, 6) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 5:
                    scrollMillis = this.count;
                    speedPx = this.factor;
                    ResultKt.throwOnFailure(obj);
                    if (this.pauseAtEdge(speedPx, scrollMillis, 6) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            do {
                AnimationSpec forwardSpec = ComposeInteraction.tween(scrollMillis, 0, EasingKt.getLinearEasing(), 2);
                this.factor = speedPx;
                this.count = scrollMillis;
                this.label = 3;
                if (ComposeInteraction.animateTo(
                    this.animatable, Float.valueOf(-this.primaryFactor), forwardSpec, null, null, 12, this
                ) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                if (this.pauseAtEdge(speedPx, scrollMillis, 4) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                if (this.scrollBackToStart(speedPx, scrollMillis) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            } while (this.pauseAtEdge(speedPx, scrollMillis, 6) != coroutineSuspended);
            return coroutineSuspended;
        }

        private Object pauseAtEdge(float speedPx, int scrollMillis, int nextLabel) {
            this.factor = speedPx;
            this.count = scrollMillis;
            this.label = nextLabel;
            return KotlinStdlib.delayDuration(DurationKt.toDuration(900, DurationUnit.MILLISECONDS), this);
        }

        private Object scrollBackToStart(float speedPx, int scrollMillis) {
            AnimationSpec linearSpec = ComposeInteraction.tween(scrollMillis, 0, EasingKt.getLinearEasing(), 2);
            this.factor = speedPx;
            this.count = scrollMillis;
            this.label = 5;
            return ComposeInteraction.animateTo(
                this.animatable, Float.valueOf(0.0F), linearSpec, null, null, 12, this
            );
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(
                this.enabled, this.primaryFactor, this.animatable,
                this.density, this.secondaryFactor, continuation
            );
        }
    }
}
