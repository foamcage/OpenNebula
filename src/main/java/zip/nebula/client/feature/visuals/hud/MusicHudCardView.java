package zip.nebula.client.feature.visuals.hud;

import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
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
import zip.nebula.client.feature.visuals.MusicHudFeature;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class MusicHudCardView {
    public static final MusicHudCardView INSTANCE = new MusicHudCardView();
    public static Function3 function = ComposableLambdaKt.composableLambdaInstance(
        166791861,
        false,
        (Function3) (boxScope, composer, number) -> MusicHudCardView.composeContent(
            (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
        )
    );

    public final Function3 getFunction() {
        return function;
    }

    private static final int resolveCountForUiState(MutableState state) {
        State readable = state;
        return ((Number) readable.getValue()).intValue();
    }

    private static final void processUiState(MutableState state, int idx) {
        state.setValue(Integer.valueOf(idx));
    }

    private static final long resolveTimestampForUiState(MutableState state) {
        State readable = state;
        return ((Number) readable.getValue()).longValue();
    }

    private static final void processUiStateAlt(MutableState state, long longVal) {
        state.setValue(Long.valueOf(longVal));
    }

    public static final float transformRatio(float floatVal) {
        return floatVal;
    }

    public static final Unit onDrawScope(DrawScope drawScope) {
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

    private static String resolveSongTitle(MusicHudFeature.MediaState mediaState) {
        if (mediaState != null && mediaState.getTitle() != null) {
            return mediaState.getTitle();
        }
        return "No song playing";
    }

    private static String resolveSongArtist(MusicHudFeature.MediaState mediaState) {
        if (mediaState != null && mediaState.getArtist() != null) {
            return mediaState.getArtist();
        }
        return "Unknown artist";
    }

    private static String formatPlaybackDuration(int currentSeconds, int totalSeconds) {
        return String.format(
            "%d:%02d / %d:%02d",
            currentSeconds / 60,
            currentSeconds % 60,
            totalSeconds / 60,
            totalSeconds % 60
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(
        MusicHudFeature.MediaState mediaState,
        String thumbnail,
        Painter painter,
        String title,
        String artist,
        float progress,
        String timeLabel,
        MutableState positionMsState,
        BoxScope boxScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            MeasurePolicy rootPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rootPolicy, Modifier.Companion);

            Modifier rowModifier = ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(12.0F));
            Arrangement.HorizontalOrVertical rowSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(12.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(rowSpacing, Alignment.Companion.getCenterVertically(), composer, 54);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            if (thumbnail != null && !thumbnail.isEmpty()) {
                composer.startReplaceGroup(550776376);
                Modifier artModifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(56.0F));
                artModifier = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(artModifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))),
                    ColorKt.Color(4280427042L),
                    null,
                    2
                );
                ImageKt.Image(
                    painter, "Album Art", artModifier, null, ContentScale.Companion.getCrop(),
                    0.0F, null, composer, 24624 | Painter.$stable, 104
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(551211244);
                Modifier iconBoxMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(56.0F));
                iconBoxMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(iconBoxMod, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))),
                    ColorKt.Color(4280427042L),
                    null,
                    2
                );
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter,
                    "Album Art",
                    ComposeLayout.paddingAll(iconBoxMod, ComposeUnits.dp(14.0F)),
                    ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                    composer,
                    48 | Painter.$stable,
                    0
                );
                composer.endReplaceGroup();
            }

            Modifier infoColumnMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            MeasurePolicy infoPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getStart(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, infoPolicy, infoColumnMod);

            MeasurePolicy textGroupPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, textGroupPolicy, Modifier.Companion);
            int ellipsis = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                title, null, ThemeColors.INSTANCE.hudTextPrimary(composer, 6), null, TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, ellipsis, false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 24576, 24960, 110570
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                artist, null, ThemeColors.INSTANCE.hudTextSecondary(composer, 6), null, TextUnitKt.getSp(11),
                null, null, null, 0L, null, null, 0L, ellipsis, false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 24960, 110570
            );
            composer.endNode();

            MeasurePolicy progressGroupPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, progressGroupPolicy, Modifier.Companion);

            boolean progressChanged = composer.changed(progress);
            Object cachedProgressFn = composer.rememberedValue();
            Function0 progressProvider;
            if (!progressChanged && cachedProgressFn != Composer.Companion.getEmpty()) {
                progressProvider = (Function0) cachedProgressFn;
            } else {
                progressProvider = () -> MusicHudCardView.transformRatio(progress);
                composer.updateRememberedValue(progressProvider);
            }

            Modifier barModifier = ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(4.0F));
            long primaryColor = ThemeColors.INSTANCE.primary(composer, 6);
            long trackColor = ThemeColors.INSTANCE.progressTrack(composer, 6);
            int strokeCap = ComposeGraphics.strokeCapRound();
            Object cachedDrawStop = composer.rememberedValue();
            Function1 drawStopIndicator;
            if (cachedDrawStop == Composer.Companion.getEmpty()) {
                drawStopIndicator = drawScope -> MusicHudCardView.onDrawScope((DrawScope) drawScope);
                composer.updateRememberedValue(drawStopIndicator);
            } else {
                drawStopIndicator = (Function1) cachedDrawStop;
            }
            ComposeUiReflectBridge.ProgressIndicatorKt_LinearProgressIndicator_GJbTh5U(
                progressProvider, barModifier, primaryColor, trackColor, strokeCap, 0.0F, drawStopIndicator, composer, 1572912, 32
            );

            Modifier timeRowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            MeasurePolicy timeRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getEnd(), Alignment.Companion.getTop(), composer, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, timeRowPolicy, timeRowMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                timeLabel, null, ThemeColors.INSTANCE.hudTextMuted(composer, 6), null, TextUnitKt.getSp(9),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 24576, 0, 131050
            );
            composer.endNode();
            composer.endNode();
            composer.endNode();
            composer.endNode();

            List lyrics = mediaState != null ? mediaState.getLyrics() : null;
            if (MusicHudFeature.INSTANCE.getShowLyrics() && lyrics != null && !lyrics.isEmpty()) {
                composer.startReplaceGroup(-2131651360);
                long lyricTimestampMs = resolveTimestampForUiState(positionMsState) + 300L;
                float padDp = ComposeUnits.dp(12.0F);
                MusicLyricScrollView.processItems(
                    lyrics,
                    lyricTimestampMs,
                    ComposeLayout.paddingLTRB(Modifier.Companion, padDp, 0.0F, padDp, padDp, 2),
                    composer,
                    384,
                    0
                );
                composer.endReplaceGroup();
            } else {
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
    public static final Unit composeContent(BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            MusicHudFeature.MediaState mediaState = MusicHudFeature.INSTANCE.getUiState();
            String songTitle = resolveSongTitle(mediaState);
            String songArtist = resolveSongArtist(mediaState);
            int duration = mediaState != null ? mediaState.getDuration() : 0;
            int initialPosition = mediaState != null ? mediaState.getPosition() : 0;

            Object cachedPosState = composer.rememberedValue();
            MutableState positionSecState;
            if (cachedPosState == Composer.Companion.getEmpty()) {
                positionSecState = ComposeStateUtils.mutableStateOf(initialPosition);
                composer.updateRememberedValue(positionSecState);
            } else {
                positionSecState = (MutableState) cachedPosState;
            }

            String thumbnail = mediaState != null ? mediaState.getThumbnail() : null;
            String rawTitle = mediaState != null ? mediaState.getTitle() : null;
            Integer rawPosition = mediaState != null ? Integer.valueOf(mediaState.getPosition()) : null;
            Boolean rawPlaying = mediaState != null ? Boolean.valueOf(mediaState.isPlaying()) : null;

            boolean stateChanged = composer.changedInstance(mediaState);
            Object cachedSyncTask = composer.rememberedValue();
            Function2 syncTask;
            if (!stateChanged && cachedSyncTask != Composer.Companion.getEmpty()) {
                syncTask = (Function2) cachedSyncTask;
            } else {
                syncTask = new MusicHudCardView.AsyncTaskPrimaryTask(mediaState, positionSecState, null);
                composer.updateRememberedValue(syncTask);
            }
            EffectsKt.LaunchedEffect(rawTitle, rawPosition, syncTask, composer, 0);

            boolean tickChanged = composer.changedInstance(mediaState) | composer.changed(duration);
            Object cachedTickTask = composer.rememberedValue();
            Function2 tickTask;
            if (!tickChanged && cachedTickTask != Composer.Companion.getEmpty()) {
                tickTask = (Function2) cachedTickTask;
            } else {
                tickTask = new MusicHudCardView.AsyncTaskPrimaryTaskPrimary(mediaState, duration, positionSecState, null);
                composer.updateRememberedValue(tickTask);
            }
            EffectsKt.LaunchedEffect(rawTitle, rawPlaying, tickTask, composer, 0);

            Object cachedInitTask = composer.rememberedValue();
            Function2 initTask;
            if (cachedInitTask == Composer.Companion.getEmpty()) {
                initTask = new MusicHudCardView.AsyncTask(null);
                composer.updateRememberedValue(initTask);
            } else {
                initTask = (Function2) cachedInitTask;
            }
            EffectsKt.LaunchedEffect(Unit.INSTANCE, initTask, composer, 6);

            Object cachedMsState = composer.rememberedValue();
            MutableState positionMsState;
            if (cachedMsState == Composer.Companion.getEmpty()) {
                positionMsState = ComposeStateUtils.mutableStateOf((long) initialPosition * 1000L);
                composer.updateRememberedValue(positionMsState);
            } else {
                positionMsState = (MutableState) cachedMsState;
            }

            boolean frameTaskChanged = composer.changedInstance(mediaState);
            Object cachedFrameTask = composer.rememberedValue();
            Function2 frameTask;
            if (!frameTaskChanged && cachedFrameTask != Composer.Companion.getEmpty()) {
                frameTask = (Function2) cachedFrameTask;
            } else {
                frameTask = new MusicHudCardView.AsyncTaskPrimary(mediaState, positionMsState, null);
                composer.updateRememberedValue(frameTask);
            }
            EffectsKt.LaunchedEffect(rawTitle, rawPosition, rawPlaying, frameTask, composer, 0);

            int currentSec = resolveCountForUiState(positionSecState);
            float progress = duration > 0 ? RangesKt.coerceIn((float) currentSec / (float) duration, 0.0F, 1.0F) : 0.0F;
            boolean timeChanged = composer.changed(currentSec) | composer.changed(duration);
            Object cachedTimeStr = composer.rememberedValue();
            String formattedTime;
            if (!timeChanged && cachedTimeStr != Composer.Companion.getEmpty()) {
                formattedTime = (String) cachedTimeStr;
            } else {
                formattedTime = formatPlaybackDuration(currentSec, duration);
                composer.updateRememberedValue(formattedTime);
            }

            String encodedArt = thumbnail != null ? thumbnail : "";
            Painter bitmapPainter = ComposeImageResources.rememberBase64BitmapPainter(encodedArt, 0, composer, 0, 2);
            Painter resolvedPainter;
            if (bitmapPainter == null) {
                composer.startReplaceGroup(1373256047);
                resolvedPainter = ComposeImageResources.rememberIconPainter("music", composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1373254652);
                composer.endReplaceGroup();
                resolvedPainter = bitmapPainter;
            }

            MacroHudComponents.renderSection(
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(280.0F)),
                0.0F,
                0.0F,
                ComposableLambdaKt.rememberComposableLambda(
                    2001312385,
                    true,
                    (Function3) (scope, c, n) -> MusicHudCardView.composeContent(
                        mediaState, thumbnail, resolvedPainter, songTitle, songArtist, progress,
                        formattedTime, positionMsState, (BoxScope) scope, (Composer) c, ((Number) n).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                3078,
                6
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            MusicHudFeature.INSTANCE.runNativeAction();
            return Unit.INSTANCE;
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

        public AsyncTaskPrimary(MusicHudFeature.MediaState mediaState, MutableState uiState, Continuation continuation) {
            super(2, continuation);
            this.asyncTaskPrimary = mediaState;
            this.uiState = uiState;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            long basePositionMs;
            long startFrameMs;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    basePositionMs = (long) (this.asyncTaskPrimary != null ? this.asyncTaskPrimary.getPosition() : 0) * 1000L;
                    if (this.asyncTaskPrimary == null || !this.asyncTaskPrimary.isPlaying()) {
                        MusicHudCardView.processUiStatePrimaryAlt(this.uiState, basePositionMs);
                        return Unit.INSTANCE;
                    }
                    Function1 initialFrameFn = n -> MusicHudCardView.AsyncTaskPrimary.transformTimestamp(KotlinReflectBridge.unboxLong(n));
                    this.timestamp = basePositionMs;
                    this.label = 1;
                    Object firstFrame = MonotonicFrameClockKt.withFrameMillis(initialFrameFn, this);
                    if (firstFrame == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    startFrameMs = ((Number) firstFrame).longValue();
                    break;
                case 1:
                    basePositionMs = this.timestamp;
                    ResultKt.throwOnFailure(obj);
                    startFrameMs = ((Number) obj).longValue();
                    break;
                case 2:
                    startFrameMs = this.timestampPrimary;
                    basePositionMs = this.timestamp;
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            Function1 tickCallback;
            do {
                final long capBase = basePositionMs;
                final long capStart = startFrameMs;
                tickCallback = n -> MusicHudCardView.AsyncTaskPrimary.onTimestamp(capBase, capStart, this.uiState, KotlinReflectBridge.unboxLong(n));
                this.timestamp = basePositionMs;
                this.timestampPrimary = startFrameMs;
                this.label = 2;
            } while (MonotonicFrameClockKt.withFrameMillis(tickCallback, this) != coroutineSuspended);
            return coroutineSuspended;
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

        public static final Unit onTimestamp(long baseMs, long startMs, MutableState state, long nowMs) {
            MusicHudCardView.processUiStatePrimaryAlt(state, baseMs + (nowMs - startMs));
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

        public AsyncTaskPrimaryTask(MusicHudFeature.MediaState mediaState, MutableState uiState, Continuation continuation) {
            super(2, continuation);
            this.asyncTaskPrimary = mediaState;
            this.uiState = uiState;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            MusicHudCardView.processUiStatePrimary(
                this.uiState, this.asyncTaskPrimary != null ? this.asyncTaskPrimary.getPosition() : 0
            );
            return Unit.INSTANCE;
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

        public AsyncTaskPrimaryTaskPrimary(
            MusicHudFeature.MediaState mediaState, int durationSec, MutableState uiState, Continuation continuation
        ) {
            super(2, continuation);
            this.asyncTaskPrimary = mediaState;
            this.coroutineLabel = durationSec;
            this.uiState = uiState;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    incrementIfBelowDuration();
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            long oneSecond = DurationKt.toDuration(1, DurationUnit.SECONDS);
            while (this.asyncTaskPrimary != null && this.asyncTaskPrimary.isPlaying()) {
                this.label = 1;
                if (KotlinStdlib.delayDuration(oneSecond, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                incrementIfBelowDuration();
            }
            return Unit.INSTANCE;
        }

        private void incrementIfBelowDuration() {
            int current = MusicHudCardView.resolveCountForUiStatePrimary(this.uiState);
            if (current < this.coroutineLabel) {
                MusicHudCardView.processUiStatePrimary(this.uiState, current + 1);
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new MusicHudCardView.AsyncTaskPrimaryTaskPrimary(
                this.asyncTaskPrimary, this.coroutineLabel, this.uiState, continuation
            );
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
