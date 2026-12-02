package zip.nebula.client.ui.widget.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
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
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.Brush.Companion;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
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
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class MarqueeTextWidget {

    public static final Unit resolveGraphicsLayerScope(GraphicsLayerScope graphicsLayerScope) {
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setCompositingStrategy_aDBOjCE(graphicsLayerScope, ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getOffscreen__NrFUSI(androidx.compose.ui.graphics.CompositingStrategy.Companion));
        return Unit.INSTANCE;
    }

    public static final Unit getAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setTranslationX(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        return Unit.INSTANCE;
    }

    public static final void renderSection(String str, boolean flag, Modifier modifier, TextStyle textStyle, long longVal, long longVal2, FontWeight fontWeight, float floatVal, float floatVal2, Composer composer2, int idx, int defaultFlags) {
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
                byte sizeDp = 16;
                floatVal = ComposeUnits.dp((float) sizeDp);
            }
            if ((defaultFlags & 256) != 0) {
                byte sizeDp2 = 32;
                floatVal2 = ComposeUnits.dp((float) sizeDp2);
            }
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            obj = composer2.rememberedValue();
            boolean matched = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableIntState intState = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(intState);
                item = intState;
            } else {
                item = obj;
            }
            MutableIntState intState2 = (MutableIntState) item;
            Object cachedValue = composer2.rememberedValue();
            boolean matched2 = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableIntState intState3 = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(intState3);
                item = intState3;
            } else {
                item = cachedValue;
            }
            MutableIntState intState4 = (MutableIntState) item;
            float amount = (float) RangesKt.coerceAtLeast(resolveCount(intState4) - resolveCountPrimary(intState2), 0);
            matched = false;
            matched2 = false;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp3 = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Animatable animatable = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(animatable);
                item = animatable;
            } else {
                item = cachedValue2;
            }
            Animatable animatable2 = (Animatable) item;
            item = flag;
            Object amount2 = amount;
            matched = (index & 112) == 32 | composer2.changed(amount) | composer2.changedInstance(animatable2) | composer2.changed(density) | (index & 234881024) == 67108864;
            matched2 = false;
            cachedValue2 = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item2;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                Float amount3 = ((Float) amount2);
                Boolean boolVal = (Boolean) item;
                Function2 asyncTask = new MarqueeTextWidget.AsyncTask(flag, amount, animatable2, density, floatVal2, null);
                item = boolVal;
                amount2 = amount3;
                composer2.updateRememberedValue(asyncTask);
                item2 = asyncTask;
            }
            EffectsKt.LaunchedEffect(item, amount2, (Function2) item2, composer2, 14 & index >> 3);
            item = modifier;
            matched = false;
            matched2 = false;
            cachedValue2 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Function1 callback = intSize -> MarqueeTextWidget.resolveCounterStatePrimary(intState2, (androidx.compose.ui.unit.IntSize) intSize);
                item = modifier;
                Object callback2 = callback;
                composer2.updateRememberedValue(callback2);
                amount2 = ((callback2));
            } else {
                amount2 = cachedValue2;
            }
            item = ClipKt.clipToBounds(OnRemeasuredModifierKt.onSizeChanged((Modifier) item, (kotlin.jvm.functions.Function1)(amount2)));
            matched = false;
            matched2 = false;
            cachedValue2 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Modifier modifier2 = (Modifier) item;
                Function1 callback3 = graphicsLayerScope -> MarqueeTextWidget.resolveGraphicsLayerScope((androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier2;
                Object callback4 = callback3;
                composer2.updateRememberedValue(callback4);
                amount2 = ((callback4));
            } else {
                amount2 = cachedValue2;
            }
            item = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (kotlin.jvm.functions.Function1)(amount2));
            matched = composer2.changed(amount) | (index & 29360128) == 8388608 | composer2.changedInstance(animatable2);
            matched2 = false;
            cachedValue2 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                amount2 = cachedValue2;
            } else {
                Modifier modifier3 = (Modifier) item;
                final float captured1 = floatVal;
                Function1 callback5 = contentDrawScope -> MarqueeTextWidget.resolveFactor(amount, captured1, animatable2, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope);
                item = modifier3;
                Object callback6 = callback5;
                composer2.updateRememberedValue(callback6);
                amount2 = ((callback6));
            }
            obj = DrawModifierKt.drawWithContent((Modifier) item, (kotlin.jvm.functions.Function1)(amount2));
            sizeDp3 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            item = SizeKt.wrapContentWidth(Modifier.Companion, Alignment.Companion.getStart(), true);
            boolean matched3 = false;
            Object cachedValue3 = composer2.rememberedValue();
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Modifier modifier5 = (Modifier) item;
                Function1 callback7 = intSize -> MarqueeTextWidget.resolveCounterState(intState4, (androidx.compose.ui.unit.IntSize) intSize);
                item = modifier5;
                Object callback8 = callback7;
                composer2.updateRememberedValue(callback8);
                amount2 = ((callback8));
            } else {
                amount2 = cachedValue3;
            }
            item = OnRemeasuredModifierKt.onSizeChanged((Modifier) item, (kotlin.jvm.functions.Function1)(amount2));
            matched3 = composer2.changedInstance(animatable2);
            cachedValue3 = composer2.rememberedValue();
            if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
                amount2 = cachedValue3;
            } else {
                Modifier modifier6 = (Modifier) item;
                Function1 callback9 = graphicsLayerScope -> MarqueeTextWidget.getAnimatable(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier6;
                Object callback10 = callback9;
                composer2.updateRememberedValue(callback10);
                amount2 = ((callback10));
            }
            Modifier modifier7 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (kotlin.jvm.functions.Function1)(amount2));
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier7, longVal, null, longVal2, null, fontWeight, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle, composer2, 14 & index | 896 & index >> 6 | 57344 & index >> 3 | 3670016 & index, 27648 | 29360128 & index << 12, 106408);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            final androidx.compose.ui.text.TextStyle captured3 = textStyle;
            final long captured4 = longVal;
            final long captured5 = longVal2;
            final androidx.compose.ui.text.font.FontWeight captured6 = fontWeight;
            final float captured7 = floatVal;
            final float captured8 = floatVal2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MarqueeTextWidget.renderContent(str, flag, captured2, captured3, captured4, captured5, captured6, captured7, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final int resolveCount(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
    }

    public static final Unit renderContent(String str, boolean flag, Modifier modifier, TextStyle textStyle, long longVal, long longVal2, FontWeight fontWeight, float floatVal, float floatVal2, int idx, int index, Composer composer, int changed) {
        renderSection(str, flag, modifier, textStyle, longVal, longVal2, fontWeight, floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveFactor(float floatVal, float floatVal2, Animatable animatable, ContentDrawScope contentDrawScope) {
        contentDrawScope.drawContent();
        if (floatVal <= 0.0F) {
            return Unit.INSTANCE;
        } else {
            float amount = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, floatVal2);
            long val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            int idx = (int) (val >> 32);
            float amount2 = RangesKt.coerceAtMost(amount, Float.intBitsToFloat(idx) / 2.0F);
            float amount3 = RangesKt.coerceIn(-KotlinReflectBridge.unboxFloat(animatable.getValue()) / amount2, 0.0F, 1.0F);
            float amount4 = RangesKt.coerceIn((floatVal + KotlinReflectBridge.unboxFloat(animatable.getValue())) / amount2, 0.0F, 1.0F);
            if (amount3 > 0.0F) {
                DrawScope drawScope = contentDrawScope;
                Companion Companion = androidx.compose.ui.graphics.Brush.Companion;
                Color[] colors = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - amount3)), ComposeGraphics.colorBox(ComposeGraphics.colorBlack()) };
                androidx.compose.ui.graphics.Brush brush = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(Companion, CollectionsKt.listOf(colors), 0.0F, amount2, 0, 8, null);
                long val2 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
                int index = (int) (val2 & 4294967295L);
                float amount5 = Float.intBitsToFloat(index);
                long val3 = (long) Float.floatToRawIntBits(amount2);
                long val4 = (long) Float.floatToRawIntBits(amount5);
                ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope, brush, 0L, ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L), 0.0F, null, null, ComposeGraphics.blendModeDstIn(), 58, null);
            }
            if (amount4 > 0.0F) {
                DrawScope drawScope2 = contentDrawScope;
                Companion Companion2 = androidx.compose.ui.graphics.Brush.Companion;
                Color[] colors2 = new Color[] { ComposeGraphics.colorBox(ComposeGraphics.colorBlack()), ComposeGraphics.colorBox(ComposeGraphics.colorWithAlpha(ComposeGraphics.colorBlack(), 1.0F - amount4)) };
                List list = CollectionsKt.listOf(colors2);
                long val5 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
                int index2 = (int) (val5 >> 32);
                int index3 = 0;
                float amount6 = Float.intBitsToFloat(index2) - amount2;
                long val6 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
                index2 = (int) (val6 >> 32);
                index3 = 0;
                androidx.compose.ui.graphics.Brush brush2 = ComposeGraphicsReflectBridge.Brush$Companion_horizontalGradient_8A_3gB4$default(Companion2, list, amount6, Float.intBitsToFloat(index2), 0, 8, null);
                long val7 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
                index2 = (int) (val7 >> 32);
                index3 = 0;
                float amount7 = Float.intBitsToFloat(index2) - amount2;
                float amount8 = 0.0F;
                long val8 = (long) Float.floatToRawIntBits(amount7);
                long val9 = (long) Float.floatToRawIntBits(amount8);
                long val10 = ComposeUnits.offset(val8 << 32 | val9 & 4294967295L);
                long val11 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
                index3 = (int) (val11 & 4294967295L);
                amount8 = Float.intBitsToFloat(index3);
                long val12 = (long) Float.floatToRawIntBits(amount2);
                val9 = (long) Float.floatToRawIntBits(amount8);
                ComposeGraphicsReflectBridge.DrawScope_drawRect_AsUm42w$default(drawScope2, brush2, val10, ComposeUnits.sizeRaw(val12 << 32 | val9 & 4294967295L), 0.0F, null, null, ComposeGraphics.blendModeDstIn(), 56, null);
            }
            return Unit.INSTANCE;
        }
    }

    public static final Unit resolveCounterState(MutableIntState intState, IntSize intSize) {
        long val = ComposeUnits.intSizeUnbox(intSize);
        resetCounterStatePrimary(intState, (int) (val >> 32));
        return Unit.INSTANCE;
    }

    private static final void resetCounterState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    public static final Unit resolveCounterStatePrimary(MutableIntState intState, IntSize intSize) {
        long val = ComposeUnits.intSizeUnbox(intSize);
        resetCounterState(intState, (int) (val >> 32));
        return Unit.INSTANCE;
    }

    private static final void resetCounterStatePrimary(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    private static final int resolveCountPrimary(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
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

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((MarqueeTextWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            float amount;
            int idx;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!this.enabled) {
                        Animatable animatable2 = this.animatable;
                        Float amount2 = Float.valueOf(0.0F);
                        AnimationSpec animationSpec = ComposeInteraction.tween(250, 0, EasingKt.getFastOutSlowInEasing(), 2);
                        Continuation continuation = this;
                        this.label = 1;
                        if (ComposeInteraction.animateTo(animatable2, amount2, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        return Unit.INSTANCE;
                    }
                    if (this.primaryFactor <= 0.0F) {
                        Animatable animatable3 = this.animatable;
                        Float amount3 = Float.valueOf(0.0F);
                        AnimationSpec animationSpec2 = ComposeInteraction.tween(250, 0, EasingKt.getFastOutSlowInEasing(), 2);
                        Continuation continuation2 = this;
                        this.label = 1;
                        if (ComposeInteraction.animateTo(animatable3, amount3, animationSpec2, null, null, 12, continuation2) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        return Unit.INSTANCE;
                    }
                    Density density2 = this.density;
                    float secondaryFactor2 = this.secondaryFactor;
                    boolean flag = false;
                    amount = ComposeUnits.densityToPx(density2, secondaryFactor2);
                    idx = RangesKt.coerceAtLeast(MathKt.roundToInt(this.primaryFactor / amount * (float) 1000), 300);
                    long val = DurationKt.toDuration(400, DurationUnit.MILLISECONDS);
                    Continuation continuation3 = this;
                    this.factor = amount;
                    this.count = idx;
                    this.label = 2;
                    if (KotlinStdlib.delayDuration(val, continuation3) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                case 2:
                    idx = this.count;
                    amount = this.factor;
                    ResultKt.throwOnFailure(obj);
                    break;
                case 3:
                    idx = this.count;
                    amount = this.factor;
                    ResultKt.throwOnFailure(obj);
                    long val2 = DurationKt.toDuration(900, DurationUnit.MILLISECONDS);
                    Continuation continuation4 = this;
                    this.factor = amount;
                    this.count = idx;
                    this.label = 4;
                    if (KotlinStdlib.delayDuration(val2, continuation4) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    Animatable animatable4 = this.animatable;
                    Float amount4 = Float.valueOf(0.0F);
                    AnimationSpec animationSpec3 = ComposeInteraction.tween(idx, 0, EasingKt.getLinearEasing(), 2);
                    Continuation continuation5 = this;
                    this.factor = amount;
                    this.count = idx;
                    this.label = 5;
                    if (ComposeInteraction.animateTo(animatable4, amount4, animationSpec3, null, null, 12, continuation5) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    val2 = DurationKt.toDuration(900, DurationUnit.MILLISECONDS);
                    continuation4 = this;
                    this.factor = amount;
                    this.count = idx;
                    this.label = 6;
                    if (KotlinStdlib.delayDuration(val2, continuation4) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 4:
                    idx = this.count;
                    amount = this.factor;
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable5 = this.animatable;
                    Float amount5 = Float.valueOf(0.0F);
                    AnimationSpec animationSpec4 = ComposeInteraction.tween(idx, 0, EasingKt.getLinearEasing(), 2);
                    Continuation continuation6 = this;
                    this.factor = amount;
                    this.count = idx;
                    this.label = 5;
                    if (ComposeInteraction.animateTo(animatable5, amount5, animationSpec4, null, null, 12, continuation6) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    long val3 = DurationKt.toDuration(900, DurationUnit.MILLISECONDS);
                    Continuation continuation7 = this;
                    this.factor = amount;
                    this.count = idx;
                    this.label = 6;
                    if (KotlinStdlib.delayDuration(val3, continuation7) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 5:
                    idx = this.count;
                    amount = this.factor;
                    ResultKt.throwOnFailure(obj);
                    long val4 = DurationKt.toDuration(900, DurationUnit.MILLISECONDS);
                    Continuation continuation8 = this;
                    this.factor = amount;
                    this.count = idx;
                    this.label = 6;
                    if (KotlinStdlib.delayDuration(val4, continuation8) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 6:
                    idx = this.count;
                    amount = this.factor;
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            long val5;
            Continuation continuation9;
            do {
                Animatable animatable6 = this.animatable;
                Float amount6 = Float.valueOf(-this.primaryFactor);
                AnimationSpec animationSpec5 = ComposeInteraction.tween(idx, 0, EasingKt.getLinearEasing(), 2);
                Continuation continuation10 = this;
                this.factor = amount;
                this.count = idx;
                this.label = 3;
                if (ComposeInteraction.animateTo(animatable6, amount6, animationSpec5, null, null, 12, continuation10) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                val5 = DurationKt.toDuration(900, DurationUnit.MILLISECONDS);
                continuation9 = this;
                this.factor = amount;
                this.count = idx;
                this.label = 4;
                if (KotlinStdlib.delayDuration(val5, continuation9) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                Animatable animatable7 = this.animatable;
                Float amount7 = Float.valueOf(0.0F);
                animationSpec5 = ComposeInteraction.tween(idx, 0, EasingKt.getLinearEasing(), 2);
                continuation10 = this;
                this.factor = amount;
                this.count = idx;
                this.label = 5;
                if (ComposeInteraction.animateTo(animatable7, amount7, animationSpec5, null, null, 12, continuation10) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                val5 = DurationKt.toDuration(900, DurationUnit.MILLISECONDS);
                continuation9 = this;
                this.factor = amount;
                this.count = idx;
                this.label = 6;
            } while (KotlinStdlib.delayDuration(val5, continuation9) != coroutineSuspended);
            return coroutineSuspended;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(boolean enabled2, float primaryFactor2, Animatable animatable2, Density density2, float secondaryFactor2, Continuation continuation) {
            super(2, continuation);
            this.enabled = enabled2;
            this.primaryFactor = primaryFactor2;
            this.animatable = animatable2;
            this.density = density2;
            this.secondaryFactor = secondaryFactor2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MarqueeTextWidget.AsyncTask(this.enabled, this.primaryFactor, this.animatable, this.density, this.secondaryFactor, continuation);
        }
    }
}
