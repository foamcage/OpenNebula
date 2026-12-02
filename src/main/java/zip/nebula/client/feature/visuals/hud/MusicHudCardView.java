package zip.nebula.client.feature.visuals.hud;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.visuals.MusicHudFeature;
public final class MusicHudCardView {

    public static final MusicHudCardView INSTANCE = new MusicHudCardView();

    public static Function3 function = ComposableLambdaKt.composableLambdaInstance(166791861, false, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> MusicHudCardView.composeContent((androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

    public final Function3 getFunction() {
        return function;
    }

    private static final int resolveCountForUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return ((Number) state2.getValue()).intValue();
    }

    private static final void processUiState(MutableState state, int idx) {
        Integer intVal = idx;
        state.setValue(intVal);
    }

    private static final long resolveTimestampForUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return ((Number) state2.getValue()).longValue();
    }

    private static final void processUiStateAlt(MutableState state, long longVal) {
        Long val = longVal;
        state.setValue(val);
    }

    public static final float transformRatio(float floatVal) {
        return floatVal;
    }

    public static final Unit onDrawScope(DrawScope drawScope) {
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(MusicHudFeature.MediaState mediaState, String str, Painter painter, String str2, String str3, float floatVal, String str4, MutableState state, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            Object Companion2 = Modifier.Companion;
            byte sizeDp2 = 12;
            Modifier modifier2 = ComposeLayout.paddingAll(((Modifier) Companion2), ComposeUnits.dp((float) sizeDp2));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 12;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            CharSequence text = str;
            if (text != null && text.length() != 0) {
                composer.startReplaceGroup(550776376);
                Modifier Companion3 = Modifier.Companion;
                byte sizeDp4 = 56;
                Companion3 = ComposeLayout.size(Companion3, ComposeUnits.dp((float) sizeDp4));
                byte sizeDp5 = 8;
                ImageKt.Image(painter, "Album Art", ComposeGraphics.backgroundDefault(ClipKt.clip(Companion3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp5))), ColorKt.Color(4280427042L), null, 2), null, ContentScale.Companion.getCrop(), 0.0F, null, composer, 24624 | Painter.$stable, 104);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(551211244);
                Modifier Companion4 = Modifier.Companion;
                byte sizeDp6 = 56;
                Companion4 = ComposeLayout.size(Companion4, ComposeUnits.dp((float) sizeDp6));
                byte sizeDp7 = 8;
                Companion4 = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion4, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp7))), ColorKt.Color(4280427042L), null, 2);
                byte sizeDp8 = 14;
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Album Art", ComposeLayout.paddingAll(Companion4, ComposeUnits.dp((float) sizeDp8)), ThemeColors.INSTANCE.hudTextPrimary(composer, 6), composer, 48 | Painter.$stable, 0);
                composer.endReplaceGroup();
            }
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp9 = 8;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
            byte sizeDp10 = 48;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start2, composer, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier4);
            byte sizeDp11 = 1;
            Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp11));
            byte sizeDp12 = 48;
            Modifier Companion5 = Modifier.Companion;
            Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical2, start3, composer, 14 & sizeDp12 >> 3 | 112 & sizeDp12 >> 3);
            int index = 112 & sizeDp12 << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, Companion5);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(13);
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color, null, sp, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, body_medium_style, composer, 24576, 24960, 110570);
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            sp = TextUnitKt.getSp(11);
            color = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
            index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str3, null, color, null, sp, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, body_medium_style, composer, 24576, 24960, 110570);
            composer.endNode();
            sizeDp11 = 2;
            Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp11));
            sizeDp12 = 48;
            Companion5 = Modifier.Companion;
            Horizontal start4 = Alignment.Companion.getStart();
            measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical3, start4, composer, 14 & sizeDp12 >> 3 | 112 & sizeDp12 >> 3);
            index = 112 & sizeDp12 << 3;
            index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, Companion5);
            columnScope = ColumnScopeInstance.INSTANCE;
            boolean changed = composer.changed(floatVal);
            Object obj = composer.rememberedValue();
            byte sizeDp13 = 0;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                Companion2 = obj;
            } else {
                Object action = (kotlin.jvm.functions.Function0) (() -> MusicHudCardView.transformRatio(floatVal));
                composer.updateRememberedValue(action);
                Companion2 = ((action));
            }
            Function0 action2 = (Function0) Companion2;
            Modifier modifier7 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp14 = 4;
            changed = false;
            modifier7 = ComposeLayout.height(modifier7, ComposeUnits.dp((float) sizeDp14));
            long color2 = ThemeColors.INSTANCE.primary(composer, 6);
            long color3 = ThemeColors.INSTANCE.progressTrack(composer, 6);
            int index4 = ComposeGraphics.strokeCapRound();
            float amount = 0.0F;
            changed = false;
            obj = composer.rememberedValue();
            sizeDp13 = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                float amount2 = 0.0F;
                int index5 = index4;
                long val = color3;
                long val2 = color2;
                Modifier modifier8 = modifier7;
                Function0 action3 = action2;
                Function1 callback = drawScope -> MusicHudCardView.onDrawScope((androidx.compose.ui.graphics.drawscope.DrawScope) drawScope);
                action2 = action3;
                modifier7 = modifier8;
                color2 = val2;
                color3 = val;
                index4 = index5;
                amount = amount2;
                composer.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            ComposeUiReflectBridge.ProgressIndicatorKt_LinearProgressIndicator_GJbTh5U(action2, modifier7, color2, color3, index4, amount, (Function1) item, composer, 1572912, 32);
            Modifier modifier9 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            androidx.compose.foundation.layout.Arrangement.Horizontal end = Arrangement.INSTANCE.getEnd();
            sizeDp13 = 54;
            androidx.compose.ui.Alignment.Vertical top2 = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy5 = RowKt.rowMeasurePolicy(end, top2, composer, 14 & sizeDp13 >> 3 | 112 & sizeDp13 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy5, modifier9);
            label85: {
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp2 = TextUnitKt.getSp(9);
                long color4 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str4, null, color4, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
                composer.endNode();
                composer.endNode();
                composer.endNode();
                composer.endNode();
                List list = mediaState != null ? mediaState.getLyrics() : null;
                if (MusicHudFeature.INSTANCE.getShowLyrics()) {
                    Collection collection = list;
                    if (collection != null && !collection.isEmpty()) {
                        composer.startReplaceGroup(-2131651360);
                        long val3 = resolveTimestampForUiState(state) + 300L;
                        Modifier Companion6 = Modifier.Companion;
                        sizeDp2 = 12;
                        float dpSize = ComposeUnits.dp((float) sizeDp2);
                        sizeDp2 = 12;
                        amount = ComposeUnits.dp((float) sizeDp2);
                        sizeDp2 = 12;
                        MusicLyricScrollView.processItems(list, val3, ComposeLayout.paddingLTRB(Companion6, dpSize, 0.0F, amount, ComposeUnits.dp((float) sizeDp2), 2), composer, 384, 0);
                        composer.endReplaceGroup();
                        break label85;
                    }
                }
                composer.startReplaceGroup(-2131241013);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(BoxScope boxScope2, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            MusicHudFeature.MediaState mediaState;
            Object str;
            label146: {
                mediaState = MusicHudFeature.INSTANCE.getUiState();
                if (mediaState != null) {
                    str = mediaState.getTitle();
                    if (str != null) {
                        break label146;
                    }
                }
                str = "No song playing";
            }
            String text;
            label141: {
                text = ((String) str);
                if (mediaState != null) {
                    str = mediaState.getArtist();
                    if (str != null) {
                        break label141;
                    }
                }
                str = "Unknown artist";
            }
            String text2 = ((String) str);
            int index = mediaState != null ? mediaState.getDuration() : 0;
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            int index2 = 0;
            if (obj == Composer.Companion.getEmpty()) {
                Object state = ComposeStateUtils.mutableStateOf(mediaState != null ? mediaState.getPosition() : 0);
                composer2.updateRememberedValue(state);
                str = ((state));
            } else {
                str = obj;
            }
            Object state2 = (str);
            String text3 = mediaState != null ? mediaState.getThumbnail() : null;
            str = mediaState != null ? mediaState.getTitle() : null;
            Object intVal = mediaState != null ? mediaState.getPosition() : null;
            flag = composer2.changedInstance(mediaState);
            Object cachedValue = composer2.rememberedValue();
            short mask = 0;
            Object item;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Integer intVal2 = ((Integer) intVal);
                String text4 = ((String) str);
                Function2 asyncTaskPrimaryTask = new MusicHudCardView.AsyncTaskPrimaryTask(mediaState, ((MutableState) state2), null);
                str = text4;
                intVal = intVal2;
                composer2.updateRememberedValue(asyncTaskPrimaryTask);
                item = asyncTaskPrimaryTask;
            }
            EffectsKt.LaunchedEffect(str, intVal, (Function2) item, composer2, 0);
            str = mediaState != null ? mediaState.getTitle() : null;
            Boolean boolVal = mediaState != null ? mediaState.isPlaying() : null;
            flag = composer2.changedInstance(mediaState) | composer2.changed(index);
            Object cachedValue2 = composer2.rememberedValue();
            mask = 0;
            if (!flag && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                Boolean boolVal2 = boolVal;
                String text5 = ((String) str);
                Function2 asyncTaskPrimaryTaskPrimary = new MusicHudCardView.AsyncTaskPrimaryTaskPrimary(mediaState, index, ((MutableState) state2), null);
                str = text5;
                boolVal = boolVal2;
                composer2.updateRememberedValue(asyncTaskPrimaryTaskPrimary);
                item = asyncTaskPrimaryTaskPrimary;
            }
            EffectsKt.LaunchedEffect(str, boolVal, (Function2) item, composer2, 0);
            Unit unit = Unit.INSTANCE;
            flag = false;
            Object cachedValue3 = composer2.rememberedValue();
            mask = 0;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Unit unit2 = unit;
                Function2 asyncTask = new MusicHudCardView.AsyncTask(null);
                unit = unit2;
                Object block = asyncTask;
                composer2.updateRememberedValue(block);
                intVal = ((block));
            } else {
                intVal = cachedValue3;
            }
            EffectsKt.LaunchedEffect(unit, (kotlin.jvm.functions.Function2)(intVal), composer2, 6);
            index2 = 0;
            Object cachedValue4 = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                Object state3 = ComposeStateUtils.mutableStateOf((long) (mediaState != null ? mediaState.getPosition() : 0) * 1000L);
                composer2.updateRememberedValue(state3);
                str = ((state3));
            } else {
                str = cachedValue4;
            }
            Object state4 = (str);
            str = mediaState != null ? mediaState.getTitle() : null;
            intVal = mediaState != null ? mediaState.getPosition() : null;
            item = mediaState != null ? mediaState.isPlaying() : null;
            boolean changed = composer2.changedInstance(mediaState);
            index2 = 0;
            Object cachedValue5 = composer2.rememberedValue();
            matched = false;
            Object item2;
            if (!changed && cachedValue5 != Composer.Companion.getEmpty()) {
                item2 = cachedValue5;
            } else {
                Boolean boolVal3 = (Boolean) item;
                Integer intVal3 = ((Integer) intVal);
                String text6 = ((String) str);
                Function2 asyncTaskPrimary = new MusicHudCardView.AsyncTaskPrimary(mediaState, ((MutableState) state4), null);
                str = text6;
                intVal = intVal3;
                item = boolVal3;
                composer2.updateRememberedValue(asyncTaskPrimary);
                item2 = asyncTaskPrimary;
            }
            EffectsKt.LaunchedEffect(str, intVal, item, (Function2) item2, composer2, 0);
            float amount = index > 0 ? RangesKt.coerceIn((float) resolveCountForUiState(((MutableState) state2)) / (float) index, 0.0F, 1.0F) : 0.0F;
            index2 = resolveCountForUiState(((MutableState) state2));
            matched = composer2.changed(index2) | composer2.changed(index);
            Object cachedValue6 = composer2.rememberedValue();
            if (!matched && cachedValue6 != Composer.Companion.getEmpty()) {
                str = cachedValue6;
            } else {
                int index3 = resolveCountForUiState(((MutableState) state2)) / 60;
                int index4 = resolveCountForUiState(((MutableState) state2)) % 60;
                int index5 = index / 60;
                int index6 = index % 60;
                String text7 = "%d:%02d / %d:%02d";
                Object[] objs = new Object[] { index3, index4, index5, index6 };
                String formatted = String.format(text7, objs);
                composer2.updateRememberedValue(formatted);
                str = formatted;
            }
            obj = str;
            str = text3;
            if (text3 == null) {
                str = "";
            }
            Painter painter = ComposeImageResources.rememberBase64BitmapPainter(((String) str), 0, composer2, 0, 2);
            Painter painter2;
            if (painter == null) {
                composer2.startReplaceGroup(1373256047);
                Painter painter3 = ComposeImageResources.rememberIconPainter("music", composer2, 6);
                composer2.endReplaceGroup();
                painter2 = painter3;
            } else {
                composer2.startReplaceGroup(1373254652);
                composer2.endReplaceGroup();
                painter2 = painter;
            }
            Painter painter4 = painter2;
            Modifier Companion = Modifier.Companion;
            mask = 280;
            matched = false;
            final MusicHudFeature.MediaState captured1 = mediaState;
            final java.lang.String captured2 = text;
            final java.lang.String captured3 = (String) obj;
            MacroHudComponents.renderSection(ComposeLayout.width(Companion, ComposeUnits.dp((float) mask)), 0.0F, 0.0F, ComposableLambdaKt.rememberComposableLambda(2001312385, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> MusicHudCardView.composeContent(captured1, text3, painter4, captured2, text2, amount, captured3, ((MutableState) state4), (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3078, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void processUiStatePrimary(MutableState state, int idx) {
        processUiState(state, idx);
    }

    public static final int resolveCountForUiStatePrimary(MutableState state) {
        return resolveCountForUiState(state);
    }

    public static final void processUiStatePrimaryAlt(MutableState state, long longVal) {
        processUiStateAlt(state, longVal);
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    MusicHudFeature.INSTANCE.runNativeAction();
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MusicHudCardView.AsyncTask(continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MusicHudCardView.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AsyncTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

        public long timestamp;

        public long timestampPrimary;

        public int label;

        public final MusicHudFeature.MediaState asyncTaskPrimary;

        public final MutableState uiState;

        public AsyncTaskPrimary(MusicHudFeature.MediaState asyncTaskPrimary2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.asyncTaskPrimary = asyncTaskPrimary2;
            this.uiState = uiState2;
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            long val;
            long val2;
            Object item;
            label41: {
                item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item2;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        val = (long) (this.asyncTaskPrimary != null ? this.asyncTaskPrimary.getPosition() : 0) * 1000L;
                        if (!(this.asyncTaskPrimary != null) || (!this.asyncTaskPrimary.isPlaying())) {
                            MusicHudCardView.processUiStatePrimaryAlt(this.uiState, val);
                            return Unit.INSTANCE;
                        }
                        item2 = ((kotlin.jvm.functions.Function1) number -> MusicHudCardView.AsyncTaskPrimary.transformTimestamp(KotlinReflectBridge.unboxLong(number)));
                        Continuation continuation = this;
                        this.timestamp = val;
                        this.label = 1;
                        item2 = MonotonicFrameClockKt.withFrameMillis((Function1) item2, continuation);
                        if (item2 == item) {
                            return item;
                        }
                        break;
                    case 1:
                        val = this.timestamp;
                        ResultKt.throwOnFailure(obj);
                        item2 = obj;
                        break;
                    case 2:
                        val2 = this.timestampPrimary;
                        val = this.timestamp;
                        ResultKt.throwOnFailure(obj);
                        break label41;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                val2 = ((Number) item2).longValue();
            }
            Function1 callback;
            Continuation continuation2;
            do {
                final long captured4 = val;
                final long captured5 = val2;
                callback = ((kotlin.jvm.functions.Function1) number -> MusicHudCardView.AsyncTaskPrimary.onTimestamp(captured4, captured5, this.uiState, KotlinReflectBridge.unboxLong(number)));
                continuation2 = this;
                this.timestamp = val;
                this.timestampPrimary = val2;
                this.label = 2;
            } while (MonotonicFrameClockKt.withFrameMillis(callback, continuation2) != item);
            return item;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MusicHudCardView.AsyncTaskPrimary(this.asyncTaskPrimary, this.uiState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MusicHudCardView.AsyncTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final long transformTimestamp(long longVal) {
            return longVal;
        }

        public static final Unit onTimestamp(long longVal, long longVal2, MutableState state, long longVal3) {
            MusicHudCardView.processUiStatePrimaryAlt(state, longVal + (longVal3 - longVal2));
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AsyncTaskPrimaryTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MusicHudFeature.MediaState asyncTaskPrimary;

        public final MutableState uiState;

        public AsyncTaskPrimaryTask(MusicHudFeature.MediaState asyncTaskPrimary2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.asyncTaskPrimary = asyncTaskPrimary2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    MusicHudCardView.processUiStatePrimary(this.uiState, this.asyncTaskPrimary != null ? this.asyncTaskPrimary.getPosition() : 0);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MusicHudCardView.AsyncTaskPrimaryTask(this.asyncTaskPrimary, this.uiState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MusicHudCardView.AsyncTaskPrimaryTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AsyncTaskPrimaryTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MusicHudFeature.MediaState asyncTaskPrimary;

        public final int coroutineLabel;

        public final MutableState uiState;

        public AsyncTaskPrimaryTaskPrimary(MusicHudFeature.MediaState asyncTaskPrimary2, int coroutineLabel2, MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.asyncTaskPrimary = asyncTaskPrimary2;
            this.coroutineLabel = coroutineLabel2;
            this.uiState = uiState2;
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
                    if (MusicHudCardView.resolveCountForUiStatePrimary(this.uiState) < this.coroutineLabel) {
                        int idx = MusicHudCardView.resolveCountForUiStatePrimary(this.uiState);
                        MusicHudCardView.processUiStatePrimary(this.uiState, idx + 1);
                    }
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while ((this.asyncTaskPrimary != null) && (this.asyncTaskPrimary.isPlaying())) {
                long val = DurationKt.toDuration(1, DurationUnit.SECONDS);
                Continuation continuation = this;
                this.label = 1;
                if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                if (MusicHudCardView.resolveCountForUiStatePrimary(this.uiState) < this.coroutineLabel) {
                    int index = MusicHudCardView.resolveCountForUiStatePrimary(this.uiState);
                    MusicHudCardView.processUiStatePrimary(this.uiState, index + 1);
                }
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MusicHudCardView.AsyncTaskPrimaryTaskPrimary(this.asyncTaskPrimary, this.coroutineLabel, this.uiState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((MusicHudCardView.AsyncTaskPrimaryTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
