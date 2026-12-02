package zip.nebula.client.ui.widget.core;

import androidx.compose.foundation.CanvasKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.LongState;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.feature.misc.duel.DuelMatchState;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.game.BoardGameLayouts;
import zip.nebula.client.ui.widget.game.BoardGameRenderer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class BoardGameCanvas {

    public static final long PLAYER_ONE_COLOR = ColorKt.Color(4289960703L);

    public static final long PLAYER_TWO_COLOR = ColorKt.Color(4294954104L);

    public static final long getPLAYER_ONE_COLOR() {
        return PLAYER_ONE_COLOR;
    }

    public static final long getPLAYER_TWO_COLOR() {
        return PLAYER_TWO_COLOR;
    }

    public static final long colorForPlayer(int playerIdx) {
        return playerIdx == 1 ? PLAYER_ONE_COLOR : PLAYER_TWO_COLOR;
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderBoardCanvas(
        DuelSessionManager.View view,
        DuelMatchState duelMatchState,
        Function1 callback,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(953988555);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, view, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyFlag(composer2, idx, 64, duelMatchState, 32, 16);
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            BoardGameAnimator animator = (BoardGameAnimator) ComposeStateUtils.remember(
                composer2, composer2.changed(view.getId()), () -> new BoardGameAnimator(duelMatchState)
            );
            MutableLongState frameTimeState = (MutableLongState) ComposeStateUtils.remember(
                composer2, composer2.changed(view.getId()), () -> SnapshotLongStateKt.mutableLongStateOf(0L)
            );
            boolean viewInstanceDirty = (index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(view));
            boolean matchStateDirty = (index & 112) == 32
                || ((index & 64) != 0 && composer2.changedInstance(duelMatchState));
            boolean animLoopDirty = composer2.changed(frameTimeState)
                | composer2.changedInstance(animator)
                | matchStateDirty
                | viewInstanceDirty;
            Function2 animLoop = (Function2) ComposeStateUtils.remember(
                composer2,
                animLoopDirty,
                () -> new BoardAnimationLoop(animator, duelMatchState, view, frameTimeState, null)
            );
            EffectsKt.LaunchedEffect(view.getId(), view.getMoves(), animLoop, composer2, 0);
            long bgColor = ThemeColors.INSTANCE.background(composer2, 6);
            long lineColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.outline(composer2, 6), 0.45F);
            long cellFillColor = ThemeColors.INSTANCE.surfaceVariant(composer2, 6);
            long onBgColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            float aspectRatio = view.getGame() == IrcMinigameType.HEX
                ? 1.3F
                : (float) view.getGame().getCount() / (float) view.getGame().getCountPrimary();
            Modifier roundedMod = ComposeGraphics.background(
                ClipKt.clip(
                    ComposeUiReflectBridge.AspectRatioKt_aspectRatio$default(modifier, aspectRatio, false, 2, null),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                bgColor,
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
            );
            Object[] pointerKeys = new Object[] { view.getId(), view.getMoves(), view.canMove() };
            boolean tapHandlerDirty = viewInstanceDirty | matchStateDirty | ((index & 896) == 256);
            Object cachedTapHandler = composer2.rememberedValue();
            PointerInputEventHandler tapHandler;
            if (!tapHandlerDirty && cachedTapHandler != Composer.Companion.getEmpty()) {
                tapHandler = (PointerInputEventHandler) cachedTapHandler;
            } else {
                tapHandler = new BoardTapHandler(view, duelMatchState, callback);
                composer2.updateRememberedValue(tapHandler);
            }
            Modifier inputMod = SuspendingPointerInputFilterKt.pointerInput(roundedMod, pointerKeys, tapHandler);
            boolean drawDirty = viewInstanceDirty
                | composer2.changedInstance(animator)
                | composer2.changed(lineColor)
                | composer2.changed(onBgColor)
                | composer2.changed(frameTimeState)
                | composer2.changed(cellFillColor)
                | composer2.changed(bgColor);
            Object cachedDraw = composer2.rememberedValue();
            Function1 drawCallback;
            if (!drawDirty && cachedDraw != Composer.Companion.getEmpty()) {
                drawCallback = (Function1) cachedDraw;
            } else {
                drawCallback = drawScope -> drawActiveBoard(
                    view, animator, lineColor, onBgColor, cellFillColor, bgColor,
                    frameTimeState, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(drawCallback);
            }
            CanvasKt.Canvas(inputMod, drawCallback, composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier captured1 = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> recomposeBoardCanvas(
                view, duelMatchState, callback, captured1, idx, defaultFlags,
                (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static long readFrameTimeMs(MutableLongState mutableLongState) {
        LongState longState = mutableLongState;
        return longState.getLongValue();
    }

    private static void writeFrameTimeMs(MutableLongState mutableLongState, long timeMs) {
        mutableLongState.setLongValue(timeMs);
    }

    public static final Unit drawActiveBoard(
        DuelSessionManager.View view,
        BoardGameAnimator animator,
        long lineColor,
        long onBgColor,
        long cellFillColor,
        long bgColor,
        MutableLongState frameTimeState,
        DrawScope drawScope
    ) {
        long nowMs = readFrameTimeMs(frameTimeState);
        switch (view.getGame()) {
            case DOTS_AND_BOXES -> BoardGameRenderer.drawDotsAndBoxesBoard(
                drawScope, animator.getCurrentState(), lineColor, onBgColor, animator, nowMs
            );
            case HEX -> BoardGameRenderer.drawHexBoard(
                drawScope, animator.getCurrentState(), lineColor, cellFillColor, animator, nowMs
            );
            default -> BoardGameRenderer.drawSquareGridBoard(
                drawScope, animator.getCurrentState(), view.canMove(),
                lineColor, cellFillColor, bgColor, animator, nowMs
            );
        }
        return Unit.INSTANCE;
    }

    public static final Unit recomposeBoardCanvas(
        DuelSessionManager.View view,
        DuelMatchState duelMatchState,
        Function1 callback,
        Modifier modifier,
        int idx,
        int index,
        Composer composer,
        int changed
    ) {
        renderBoardCanvas(
            view, duelMatchState, callback, modifier, composer,
            RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Offset gridCellCenter(IrcMinigameType gameType, float cellW, float cellH, int cellIdx) {
        float x = ((float) (cellIdx % gameType.getCount()) + 0.5F) * cellW;
        float y = ((float) (cellIdx / gameType.getCount()) + 0.5F) * cellH;
        return ComposeUnits.offsetBox(BoardGameLayouts.packOffset(x, y));
    }

    public static final Offset hexCellCenter(
        BoardGameLayouts.HexGridLayout hexGridLayout, IrcMinigameType gameType, int cellIdx
    ) {
        return ComposeUnits.offsetBox(
            hexGridLayout.getCellCenter(cellIdx / gameType.getCount(), cellIdx % gameType.getCount())
        );
    }

    public static final void writeFrameTimeMsBridge(MutableLongState mutableLongState, long timeMs) {
        writeFrameTimeMs(mutableLongState, timeMs);
    }

    public static final long readFrameTimeMsBridge(MutableLongState mutableLongState) {
        return readFrameTimeMs(mutableLongState);
    }

    public static final class BoardTapHandler implements PointerInputEventHandler {

        public final DuelSessionManager.View sessionState;

        public final DuelMatchState boardState;

        public final Function1 onCellSelected;

        public BoardTapHandler(
            DuelSessionManager.View sessionState2, DuelMatchState boardState2, Function1 onCellSelected2
        ) {
            this.sessionState = sessionState2;
            this.boardState = boardState2;
            this.onCellSelected = onCellSelected2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(
                pointerInputScope,
                null,
                null,
                null,
                (Function1) offset -> handleBoardTap(
                    this.sessionState, pointerInputScope, this.boardState, this.onCellSelected, (Offset) offset
                ),
                7,
                continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit handleBoardTap(
            DuelSessionManager.View view,
            PointerInputScope pointerInputScope,
            DuelMatchState duelMatchState,
            Function1 callback,
            Offset offset
        ) {
            if (!view.canMove()) {
                return Unit.INSTANCE;
            }
            Integer candidate = BoardGameLayouts.resolveTappedCellOrEdge(view, pointerInputScope, offset);
            if (candidate != null && duelMatchState.isCount(candidate)) {
                callback.invoke(candidate);
            }
            return Unit.INSTANCE;
        }
    }

    public static final class BoardAnimationLoop extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object spilledScope;

        public int label;

        public final BoardGameAnimator animationTracker;

        public final DuelMatchState boardState;

        public final DuelSessionManager.View sessionState;

        public final MutableLongState frameTimeMsState;

        public BoardAnimationLoop(
            BoardGameAnimator animationTracker2,
            DuelMatchState boardState2,
            DuelSessionManager.View sessionState2,
            MutableLongState frameTimeMsState2,
            Continuation continuation
        ) {
            super(2, continuation);
            this.animationTracker = animationTracker2;
            this.boardState = boardState2;
            this.sessionState = sessionState2;
            this.frameTimeMsState = frameTimeMsState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    BoardGameCanvas.writeFrameTimeMsBridge(this.frameTimeMsState, System.nanoTime() / 1_000_000L);
                    this.animationTracker.updateState(
                        this.boardState,
                        this.sessionState.getAnimatedPly() == this.boardState.getCount(),
                        BoardGameCanvas.readFrameTimeMsBridge(this.frameTimeMsState)
                    );
                    break;
                case 1:
                    MutableLongState spilledScope2 = (MutableLongState) this.spilledScope;
                    ResultKt.throwOnFailure(obj);
                    BoardGameCanvas.writeFrameTimeMsBridge(spilledScope2, KotlinReflectBridge.unboxLong(obj));
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (this.animationTracker.hasActiveAnimations(BoardGameCanvas.readFrameTimeMsBridge(this.frameTimeMsState))) {
                MutableLongState frameTimeMsState2 = this.frameTimeMsState;
                Function1 callback = number -> nanosToMillis(KotlinReflectBridge.unboxLong(number));
                Continuation continuation = this;
                this.spilledScope = frameTimeMsState2;
                this.label = 1;
                Object frameResult = MonotonicFrameClockKt.withFrameNanos(callback, continuation);
                if (frameResult == coroutineSuspended) {
                    return coroutineSuspended;
                }
                BoardGameCanvas.writeFrameTimeMsBridge(frameTimeMsState2, KotlinReflectBridge.unboxLong(frameResult));
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new BoardAnimationLoop(
                this.animationTracker, this.boardState, this.sessionState, this.frameTimeMsState, continuation
            );
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((BoardAnimationLoop) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final long nanosToMillis(long nanos) {
            return nanos / 1_000_000L;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
