package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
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
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathFillType;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.feature.misc.duel.DuelMatchState;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class BoardGameCanvas {

    public static final long PLAYER_ONE_COLOR = ColorKt.Color(4289960703L);

    public static final long PLAYER_TWO_COLOR = ColorKt.Color(4294954104L);

    public static final long getPLAYER_ONE_COLOR() {
        return PLAYER_ONE_COLOR;
    }

    public static final long getPLAYER_TWO_COLOR() {
        return PLAYER_TWO_COLOR;
    }

    private static final long colorForPlayer(int idx) {
        return idx == 1 ? PLAYER_ONE_COLOR : PLAYER_TWO_COLOR;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderBoardCanvas(DuelSessionManager.View view, DuelMatchState duelMatchState, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(953988555);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(view) : composer2.changedInstance(view)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(duelMatchState) : composer2.changedInstance(duelMatchState)) ? 32 : 16;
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
            String id = view.getId();
            boolean flag = composer2.changed(id);
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> new BoardGameAnimator(duelMatchState));
            BoardGameAnimator boardGameAnimator2 = (BoardGameAnimator) remembered;
            String id2 = view.getId();
            matched = composer2.changed(id2);
            remembered = ComposeStateUtils.remember(composer2, matched, () -> SnapshotLongStateKt.mutableLongStateOf(0L));
            MutableLongState mutableLongState2 = (MutableLongState) remembered;
            remembered = view.getId();
            Object moves = view.getMoves();
            flag = composer2.changed(mutableLongState2) | composer2.changedInstance(boardGameAnimator2) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(duelMatchState)) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(view));
            matched = false;
            Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> new BoardGameCanvas.BoardAnimationLoop(boardGameAnimator2, duelMatchState, view, mutableLongState2, null));
            EffectsKt.LaunchedEffect(remembered, moves, (Function2) remembered2, composer2, 0);
            long color = ThemeColors.INSTANCE.background(composer2, 6);
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.outline(composer2, 6), 0.45F);
            long color3 = ThemeColors.INSTANCE.surfaceVariant(composer2, 6);
            long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            float amount = view.getGame() == IrcMinigameType.HEX ? 1.3F : (float) view.getGame().getCount() / (float) view.getGame().getCountPrimary();
            remembered = ComposeUiReflectBridge.AspectRatioKt_aspectRatio$default(modifier, amount, false, 2, null);
            byte sizeDp = 8;
            boolean matched2 = false;
            remembered = ClipKt.clip((Modifier) remembered, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 8;
            matched2 = false;
            remembered = ComposeGraphics.background((Modifier) remembered, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            Object[] objs = new Object[] { view.getId(), view.getMoves(), view.canMove() };
            Object[] objs2 = objs;
            matched2 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(view)) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(duelMatchState)) | (index & 896) == 256;
            Object cachedValue = composer2.rememberedValue();
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                remembered2 = cachedValue;
            } else {
                Modifier modifier2 = (Modifier) remembered;
                PointerInputEventHandler boardTapHandler = new BoardGameCanvas.BoardTapHandler(view, duelMatchState, callback);
                remembered = modifier2;
                objs2 = objs;
                composer2.updateRememberedValue(boardTapHandler);
                remembered2 = boardTapHandler;
            }
            remembered = SuspendingPointerInputFilterKt.pointerInput((Modifier) remembered, objs2, (PointerInputEventHandler) remembered2);
            matched2 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(view)) | composer2.changedInstance(boardGameAnimator2) | composer2.changed(color2) | composer2.changed(color4) | composer2.changed(mutableLongState2) | composer2.changed(color3) | composer2.changed(color);
            cachedValue = composer2.rememberedValue();
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                moves = cachedValue;
            } else {
                Modifier modifier3 = (Modifier) remembered;
                Function1 callback2 = drawScope -> BoardGameCanvas.drawActiveBoard(view, boardGameAnimator2, color2, color4, color3, color, mutableLongState2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope);
                remembered = modifier3;
                Object callback3 = callback2;
                composer2.updateRememberedValue(callback3);
                moves = ((callback3));
            }
            CanvasKt.Canvas((Modifier) remembered, (Function1) moves, composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> BoardGameCanvas.recomposeBoardCanvas(view, duelMatchState, callback, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void drawSquareGridBoard(DrawScope drawScope, DuelMatchState duelMatchState, boolean flag, long longVal, long longVal2, long longVal3, BoardGameAnimator boardGameAnimator, long longVal4) {
        IrcMinigameType tictactoe = duelMatchState.getTICTACTOE();
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = 0;
        int index = 0;
        int index2 = (int) (val >> 32);
        int index3 = 0;
        float amount = Float.intBitsToFloat(index2) / (float) tictactoe.getCount();
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        int index4 = 0;
        int index5 = 0;
        index3 = (int) (val2 & 4294967295L);
        int index6 = 0;
        float amount2 = Float.intBitsToFloat(index3) / (float) tictactoe.getCountPrimary();
        float amount3 = Math.min(amount, amount2) * 0.34F;
        idx = 0;
        for (int i = tictactoe.getCountPrimary(); idx < i; idx++) {
            int index7 = 0;
            for (int j = tictactoe.getCount(); index7 < j; index7++) {
                float amount4 = ((float) index7 + 0.5F) * amount;
                float amount5 = ((float) idx + 0.5F) * amount2;
                byte sizeDp = 0;
                long val3 = (long) Float.floatToRawIntBits(amount4);
                long val4 = (long) Float.floatToRawIntBits(amount5);
                long val5 = ComposeUnits.offset(val3 << 32 | val4 & 4294967295L);
                index6 = duelMatchState.resolveCount(idx, index7);
                long val6 = colorForPlayer(index6);
                BoardGameAnimator.CellChange cellAnimation = boardGameAnimator.getCellAnimation(idx * tictactoe.getCount() + index7);
                float amount6 = cellAnimation != null ? cellAnimation.getProgress(longVal4) : 1.0F;
                if (tictactoe == IrcMinigameType.TIC_TAC_TOE) {
                    switch(index6) {
                        case 1:
                            boolean matched = false;
                            boolean matched2 = false;
                            long val7 = (long) Float.floatToRawIntBits(amount3);
                            long val8 = (long) Float.floatToRawIntBits(amount3);
                            long val9 = ComposeUnits.offsetMinus(val5, ComposeUnits.offset(val7 << 32 | val8 & 4294967295L));
                            matched = false;
                            matched2 = false;
                            val7 = (long) Float.floatToRawIntBits(amount3);
                            val8 = (long) Float.floatToRawIntBits(amount3);
                            long val10 = ComposeUnits.offsetPlus(val5, ComposeUnits.offset(val7 << 32 | val8 & 4294967295L));
                            float amount7 = RangesKt.coerceAtMost(amount6 * (float) 2, 1.0F);
                            sizeDp = 4;
                            boolean matched3 = false;
                            drawAnimatedStrikeSegment(drawScope, val6, val9, val10, amount7, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)));
                            float amount8 = -amount3;
                            matched = false;
                            matched2 = false;
                            val7 = (long) Float.floatToRawIntBits(amount3);
                            val8 = (long) Float.floatToRawIntBits(amount8);
                            val9 = ComposeUnits.offsetPlus(val5, ComposeUnits.offset(val7 << 32 | val8 & 4294967295L));
                            float amount9 = -amount3;
                            matched = false;
                            matched2 = false;
                            val7 = (long) Float.floatToRawIntBits(amount9);
                            val8 = (long) Float.floatToRawIntBits(amount3);
                            val10 = ComposeUnits.offsetPlus(val5, ComposeUnits.offset(val7 << 32 | val8 & 4294967295L));
                            amount7 = RangesKt.coerceAtLeast(amount6 * (float) 2 - (float) 1, 0.0F);
                            sizeDp = 4;
                            boolean matched4 = false;
                            drawAnimatedStrikeSegment(drawScope, val6, val9, val10, amount7, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)));
                            break;
                        case 2:
                            float amount10 = 360.0F * amount6;
                            boolean matched5 = false;
                            boolean matched6 = false;
                            long val11 = (long) Float.floatToRawIntBits(amount3);
                            long val12 = (long) Float.floatToRawIntBits(amount3);
                            long val13 = ComposeUnits.offsetMinus(val5, ComposeUnits.offset(val11 << 32 | val12 & 4294967295L));
                            float amount11 = amount3 * (float) 2;
                            float amount12 = amount3 * (float) 2;
                            matched5 = false;
                            matched6 = false;
                            val11 = (long) Float.floatToRawIntBits(amount11);
                            val12 = (long) Float.floatToRawIntBits(amount12);
                            long val14 = ComposeUnits.sizeRaw(val11 << 32 | val12 & 4294967295L);
                            sizeDp = 4;
                            boolean matched7 = false;
                            ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(drawScope, val6, -90.0F, amount10, false, val13, val14, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)), 0.0F, ComposeGraphics.strokeCapRound(), 0, null, 26, null), null, 0, 832, null);
                    }
                } else {
                    ComposeGraphics.drawCircle(drawScope, longVal2, amount3, val5, 0.0F, null, null, 0, 120);
                    if (index6 != 0 && tictactoe != IrcMinigameType.CONNECT_FOUR) {
                        if (tictactoe == IrcMinigameType.REVERSI && cellAnimation != null && cellAnimation.getFromValue() != 0) {
                            long val15 = colorForPlayer(amount6 < 0.5F ? cellAnimation.getFromValue() : cellAnimation.getToValue());
                            float amount13 = RangesKt.coerceAtLeast(Math.abs((float) Math.cos((double) amount6 * Math.PI)), 0.015F);
                            float amount14 = amount13;
                            float amount15 = 1.0F;
                            long val16 = val5;
                            DrawScope drawScope2 = drawScope;
                            DrawContext drawContext = drawScope.getDrawContext();
                            long val17 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
                            drawContext.getCanvas().save();
                            try {
                                DrawTransform transform = drawContext.getTransform();
                                ComposeGraphicsReflectBridge.DrawTransform_scale_0AR0LA0(transform, amount14, amount15, val16);
                                ComposeGraphics.drawCircle(drawScope2, val15, amount3, val5, 0.0F, null, null, 0, 120);
                            } finally {
                                drawContext.getCanvas().restore();
                                ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, val17);
                            }
                        } else {
                            ComposeGraphics.drawCircle(drawScope, val6, amount3 * BoardGameAnimator.COMPANION.easeOutBack(amount6), val5, 0.0F, null, null, 0, 120);
                        }
                    }
                    if (tictactoe == IrcMinigameType.REVERSI && flag && duelMatchState.isCount(idx * tictactoe.getCount() + index7)) {
                        ComposeGraphics.drawCircle(drawScope, ComposeGraphics.colorWithAlpha(colorForPlayer(duelMatchState.getCountPrimary()), 0.6F), amount3 * 0.25F, val5, 0.0F, null, null, 0, 120);
                    }
                }
            }
        }
        if (tictactoe == IrcMinigameType.CONNECT_FOUR) {
            float amount16 = 0.0F;
            float amount17 = 0.0F;
            long val18 = ComposeGraphics.drawScopeSize(drawScope);
            int index8 = (int) (val18 >> 32);
            float amount18 = Float.intBitsToFloat(index8);
            long val19 = ComposeGraphics.drawScopeSize(drawScope);
            index8 = (int) (val19 & 4294967295L);
            float amount19 = Float.intBitsToFloat(index8);
            index3 = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
            DrawScope drawScope3 = drawScope;
            DrawContext drawContext2 = drawScope.getDrawContext();
            long val20 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext2);
            drawContext2.getCanvas().save();
            try {
                DrawTransform transform2 = drawContext2.getTransform();
                ComposeGraphicsReflectBridge.DrawTransform_clipRect_N_I0leg(transform2, amount16, amount17, amount18, amount19, index3);
                DrawScope drawScope4 = drawScope3;
                int index9 = 0;
                for (int k = tictactoe.getCountPrimary(); index9 < k; index9++) {
                    int index10 = 0;
                    for (int m = tictactoe.getCount(); index10 < m; index10++) {
                        int index11 = duelMatchState.resolveCount(index9, index10);
                        if (index11 != 0) {
                            BoardGameAnimator.CellChange cellAnimation2 = boardGameAnimator.getCellAnimation(index9 * tictactoe.getCount() + index10);
                            float amount20 = cellAnimation2 != null ? cellAnimation2.getProgress(longVal4) : 1.0F;
                            float amount21 = ((float) index9 + 0.5F) * amount2;
                            float amount22 = -amount3 + (amount21 + amount3) * BoardGameAnimator.COMPANION.easeDropBounce(amount20);
                            long val21 = colorForPlayer(index11);
                            float amount23 = ((float) index10 + 0.5F) * amount;
                            long val22 = (long) Float.floatToRawIntBits(amount23);
                            long val23 = (long) Float.floatToRawIntBits(amount22);
                            ComposeGraphics.drawCircle(drawScope4, val21, amount3, ComposeUnits.offset(val22 << 32 | val23 & 4294967295L), 0.0F, null, null, 0, 120);
                        }
                    }
                }
            } finally {
                drawContext2.getCanvas().restore();
                ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext2, val20);
            }
            Path path = Path_nonAndroidKt.Path();
            Path path2 = path;
            index = 0;
            ComposeGraphicsReflectBridge.Path_setFillType_oQ8Xj4U(path, ComposeGraphicsReflectBridge.PathFillType$Companion_getEvenOdd_Rg_k1Os(PathFillType.Companion));
            ComposeGraphicsReflectBridge.Path_addRect$default(path, ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(ComposeUnits.offsetZero(), ComposeGraphics.drawScopeSize(drawScope)), null, 2, null);
            index5 = 0;
            for (int n = tictactoe.getCountPrimary(); index5 < n; index5++) {
                index6 = 0;
                for (int i2 = tictactoe.getCount(); index6 < i2; index6++) {
                    float amount24 = ((float) index6 + 0.5F) * amount;
                    float amount25 = ((float) index5 + 0.5F) * amount2;
                    long val24 = (long) Float.floatToRawIntBits(amount24);
                    long val25 = (long) Float.floatToRawIntBits(amount25);
                    long val26 = ComposeUnits.offset(val24 << 32 | val25 & 4294967295L);
                    long val27 = (long) Float.floatToRawIntBits(amount3);
                    long val28 = (long) Float.floatToRawIntBits(amount3);
                    long val29 = ComposeUnits.offsetMinus(val26, ComposeUnits.offset(val27 << 32 | val28 & 4294967295L));
                    float amount26 = amount3 * (float) 2;
                    float amount27 = amount3 * (float) 2;
                    long val30 = (long) Float.floatToRawIntBits(amount26);
                    long val31 = (long) Float.floatToRawIntBits(amount27);
                    ComposeGraphicsReflectBridge.Path_addOval$default(path2, ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(val29, ComposeUnits.sizeRaw(val30 << 32 | val31 & 4294967295L)), null, 2, null);
                }
            }
            ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(drawScope, path, longVal3, 0.0F, null, null, 0, 60, null);
            index4 = 0;
            for (int i3 = tictactoe.getCountPrimary(); index4 < i3; index4++) {
                index = 0;
                for (int i4 = tictactoe.getCount(); index < i4; index++) {
                    float amount28 = ((float) index + 0.5F) * amount;
                    float amount29 = ((float) index4 + 0.5F) * amount2;
                    long val32 = (long) Float.floatToRawIntBits(amount28);
                    long val33 = (long) Float.floatToRawIntBits(amount29);
                    long val34 = ComposeUnits.offset(val32 << 32 | val33 & 4294967295L);
                    byte sizeDp2 = 1;
                    ComposeGraphics.drawCircle(drawScope, longVal, amount3, val34, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2)), 0.0F, 0, 0, null, 30, null), null, 0, 104);
                }
            }
        }
        if (tictactoe == IrcMinigameType.TIC_TAC_TOE || tictactoe == IrcMinigameType.REVERSI) {
            idx = 1;
            for (int i5 = tictactoe.getCount(); idx < i5; idx++) {
                float amount30 = (float) idx * amount;
                float amount31 = 0.0F;
                long val35 = (long) Float.floatToRawIntBits(amount30);
                long val36 = (long) Float.floatToRawIntBits(amount31);
                long val37 = ComposeUnits.offset(val35 << 32 | val36 & 4294967295L);
                amount30 = (float) idx * amount;
                long val38 = ComposeGraphics.drawScopeSize(drawScope);
                int index12 = (int) (val38 & 4294967295L);
                float amount32 = Float.intBitsToFloat(index12);
                val35 = (long) Float.floatToRawIntBits(amount30);
                val36 = (long) Float.floatToRawIntBits(amount32);
                long val39 = ComposeUnits.offset(val35 << 32 | val36 & 4294967295L);
                byte sizeDp3 = 1;
                ComposeGraphics.drawLine(drawScope, longVal, val37, val39, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp3)), 0, null, 0.0F, null, 0, 496);
            }
            idx = 1;
            for (int i6 = tictactoe.getCountPrimary(); idx < i6; idx++) {
                float amount33 = 0.0F;
                float amount34 = (float) idx * amount2;
                long val40 = (long) Float.floatToRawIntBits(amount33);
                long val41 = (long) Float.floatToRawIntBits(amount34);
                long val42 = ComposeUnits.offset(val40 << 32 | val41 & 4294967295L);
                long val43 = ComposeGraphics.drawScopeSize(drawScope);
                int index13 = (int) (val43 >> 32);
                amount33 = Float.intBitsToFloat(index13);
                float amount35 = (float) idx * amount2;
                val40 = (long) Float.floatToRawIntBits(amount33);
                val41 = (long) Float.floatToRawIntBits(amount35);
                long val44 = ComposeUnits.offset(val40 << 32 | val41 & 4294967295L);
                byte sizeDp4 = 1;
                ComposeGraphics.drawLine(drawScope, longVal, val42, val44, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp4)), 0, null, 0.0F, null, 0, 496);
            }
        }
        drawWinningOverlay(drawScope, boardGameAnimator, longVal4, duelMatchState.getCountSecondary(), ((kotlin.jvm.functions.Function1) number -> BoardGameCanvas.gridCellCenter(tictactoe, amount, amount2, KotlinReflectBridge.unboxInt(number))));
    }

    private static final void drawConnectFourBoard(DrawScope drawScope, DuelMatchState duelMatchState, long longVal, long longVal2, BoardGameAnimator boardGameAnimator, long longVal3) {
        IrcMinigameType tictactoe = duelMatchState.getTICTACTOE();
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = 0;
        int index = (int) (val >> 32);
        int index2 = 0;
        float amount = Float.intBitsToFloat(index);
        val = ComposeGraphics.drawScopeSize(drawScope);
        idx = 0;
        index = (int) (val & 4294967295L);
        index2 = 0;
        BoardGameCanvas.DotsAndBoxesLayout dotsAndBoxesLayout = new BoardGameCanvas.DotsAndBoxesLayout(tictactoe, amount, Float.intBitsToFloat(index));
        int index3 = 0;
        for (int i = tictactoe.getCountPrimary(); index3 < i; index3++) {
            idx = 0;
            for (int j = tictactoe.getCount(); idx < j; idx++) {
                int index4 = duelMatchState.resolveCount(index3, idx);
                if (index4 != 0) {
                    long dotOffset = dotsAndBoxesLayout.getDotOffset(index3, idx);
                    long dotOffset2 = dotsAndBoxesLayout.getDotOffset(index3 + 1, idx + 1);
                    BoardGameAnimator.CellChange cellAnimation = boardGameAnimator.getCellAnimation(index3 * tictactoe.getCount() + idx);
                    float amount2 = cellAnimation != null ? cellAnimation.getProgress(longVal3) : 1.0F;
                    long color = ComposeGraphics.colorWithAlpha(colorForPlayer(index4), 0.3F * amount2);
                    int index5 = (int) (dotOffset2 >> 32);
                    int index6 = 0;
                    amount = Float.intBitsToFloat(index5);
                    index5 = (int) (dotOffset >> 32);
                    index6 = 0;
                    float amount3 = amount - Float.intBitsToFloat(index5);
                    index6 = (int) (dotOffset2 & 4294967295L);
                    amount = Float.intBitsToFloat(index6);
                    index6 = (int) (dotOffset & 4294967295L);
                    float amount4 = amount - Float.intBitsToFloat(index6);
                    long val2 = (long) Float.floatToRawIntBits(amount3);
                    long val3 = (long) Float.floatToRawIntBits(amount4);
                    ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, color, dotOffset, ComposeUnits.sizeRaw(val2 << 32 | val3 & 4294967295L), 0.0F, null, null, 0, 120, null);
                    color = colorForPlayer(index4);
                    byte sizeDp = 3;
                    ComposeGraphics.drawCircle(drawScope, color, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)) * BoardGameAnimator.COMPANION.easeOutBack(amount2), ComposeTextUnitReflectBridge.Offset_div_tuRUvjQ(ComposeUnits.offsetPlus(dotOffset, dotOffset2), 2.0F), 0.0F, null, null, 0, 120);
                }
            }
        }
        int index7 = 0;
        for (int k = tictactoe.getCountAlt(); index7 < k; index7++) {
            Pair edgeEndpoints = dotsAndBoxesLayout.getEdgeEndpoints(index7);
            long val4 = ComposeUnits.offsetUnbox((Offset) edgeEndpoints.component1());
            long val5 = ComposeUnits.offsetUnbox((Offset) edgeEndpoints.component2());
            index2 = duelMatchState.resolveCountPrimary(index7);
            byte sizeDp2 = 2;
            byte sizeDp3 = 0;
            ComposeGraphics.drawLine(drawScope, longVal, val4, val5, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2)), ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
            if (index2 != 0) {
                BoardGameAnimator.CellChange edgeAnimation = boardGameAnimator.getEdgeAnimation(index7);
                float amount5 = edgeAnimation != null ? edgeAnimation.getProgress(longVal3) : 1.0F;
                long val6 = colorForPlayer(index2);
                sizeDp3 = 3;
                drawAnimatedStrikeSegment(drawScope, val6, val4, val5, amount5, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp3)));
            }
        }
        int index8 = 0;
        int countPrimary = tictactoe.getCountPrimary();
        for (; index8 <= countPrimary; index8++) {
                idx = 0;
                int count = tictactoe.getCount();
                for (; idx <= count; idx++) {
                        byte sizeDp4 = 3;
                        ComposeGraphics.drawCircle(drawScope, longVal2, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp4)), dotsAndBoxesLayout.getDotOffset(index8, idx), 0.0F, null, null, 0, 120);
                }
        }
    }

    private static final void drawHexBoard(DrawScope drawScope, DuelMatchState duelMatchState, long longVal, long longVal2, BoardGameAnimator boardGameAnimator, long longVal3) {
        IrcMinigameType tictactoe = duelMatchState.getTICTACTOE();
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val >> 32);
        int index = 0;
        float amount = Float.intBitsToFloat(idx);
        val = ComposeGraphics.drawScopeSize(drawScope);
        idx = (int) (val & 4294967295L);
        index = 0;
        BoardGameCanvas.HexGridLayout hexGridLayout = new BoardGameCanvas.HexGridLayout(tictactoe, amount, Float.intBitsToFloat(idx));
        Pair[] pairs = new Pair[] { TuplesKt.to(0, 1), TuplesKt.to(1, 0), TuplesKt.to(1, -1), TuplesKt.to(0, -1), TuplesKt.to(-1, 0), TuplesKt.to(-1, 1) };
        List list = CollectionsKt.listOf(pairs);
        int index2 = 0;
        for (int i = tictactoe.getCountPrimary(); index2 < i; index2++) {
            int index3 = 0;
            for (int j = tictactoe.getCount(); index3 < j; index3++) {
                List cellVertices = hexGridLayout.getCellVertices(index2, index3);
                Path path = Path_nonAndroidKt.Path();
                Path path2 = path;
                int index4 = 0;
                long val2 = ComposeUnits.offsetUnbox((Offset) CollectionsKt.first(cellVertices));
                int index5 = 0;
                int index6 = (int) (val2 >> 32);
                int index7 = 0;
                float amount2 = Float.intBitsToFloat(index6);
                val2 = ComposeUnits.offsetUnbox((Offset) CollectionsKt.first(cellVertices));
                index5 = 0;
                index6 = (int) (val2 & 4294967295L);
                index7 = 0;
                path.moveTo(amount2, Float.intBitsToFloat(index6));
                Iterable iterable = CollectionsKt.drop(cellVertices, 1);
                for (Object item : iterable) {
                    long val3 = ComposeUnits.offsetUnbox((Offset) item);
                    int index8 = (int) (val3 >> 32);
                    amount2 = Float.intBitsToFloat(index8);
                    index8 = (int) (val3 & 4294967295L);
                    path2.lineTo(amount2, Float.intBitsToFloat(index8));
                }
                path2.close();
                Path path3 = path;
                index = duelMatchState.resolveCount(index2, index3);
                ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(drawScope, path, longVal2, 0.0F, null, null, 0, 60, null);
                if (index != 0) {
                    BoardGameAnimator.CellChange cellAnimation = boardGameAnimator.getCellAnimation(index2 * tictactoe.getCount() + index3);
                    float amount3 = cellAnimation != null ? cellAnimation.getProgress(longVal3) : 1.0F;
                    float amount4 = 0.6F + 0.4F * BoardGameAnimator.COMPANION.easeOutBack(amount3);
                    float amount5 = amount4;
                    float amount6 = amount4;
                    long cellCenter = hexGridLayout.getCellCenter(index2, index3);
                    DrawScope drawScope2 = drawScope;
                    index7 = 0;
                    DrawContext drawContext = drawScope.getDrawContext();
                    long val4 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
                    drawContext.getCanvas().save();
                    try {
                        DrawTransform transform = drawContext.getTransform();
                        ComposeGraphicsReflectBridge.DrawTransform_scale_0AR0LA0(transform, amount5, amount6, cellCenter);
                        ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(drawScope2, path3, ComposeGraphics.colorWithAlpha(colorForPlayer(index), amount3), 0.0F, null, null, 0, 60, null);
                    } finally {
                        drawContext.getCanvas().restore();
                        ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, val4);
                    }
                }
                byte sizeDp = 1;
                index4 = 0;
                ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(drawScope, path, longVal, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)), 0.0F, 0, 0, null, 30, null), null, 0, 52, null);
                Iterator it = list.iterator();
                index4 = 0;
                while (it.hasNext()) {
                    int index9 = index4++;
                    Pair pair = (Pair) it.next();
                    index5 = ((Number) pair.component1()).intValue();
                    int index10 = ((Number) pair.component2()).intValue();
                    index6 = tictactoe.getCountPrimary();
                    index7 = index2 + index5;
                    long val5;
                    if (!(0 <= index7) || (index7 >= index6)) {
                        val5 = PLAYER_ONE_COLOR;
                    } else {
                        index6 = tictactoe.getCount();
                        index7 = index3 + index10;
                        if ((0 <= index7) && (index7 < index6)) {
                            continue;
                        }
                        val5 = PLAYER_TWO_COLOR;
                    }
                    long val6 = val5;
                    long val7 = ComposeUnits.offsetUnbox((Offset) cellVertices.get(index9));
                    long val8 = ComposeUnits.offsetUnbox((Offset) cellVertices.get((index9 + 1) % 6));
                    byte sizeDp2 = 3;
                    ComposeGraphics.drawLine(drawScope, val6, val7, val8, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2)), ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
                }
            }
        }
        drawWinningOverlay(drawScope, boardGameAnimator, longVal3, duelMatchState.getCountSecondary(), ((kotlin.jvm.functions.Function1) number -> BoardGameCanvas.hexCellCenter(hexGridLayout, tictactoe, KotlinReflectBridge.unboxInt(number))));
    }

    private static final void drawAnimatedStrikeSegment(DrawScope drawScope, long longVal, long longVal2, long longVal3, float floatVal, float floatVal2) {
        if (!(floatVal <= 0.0F)) {
            ComposeGraphics.drawLine(drawScope, longVal, longVal2, ComposeUnits.offsetPlus(longVal2, ComposeTextUnitReflectBridge.Offset_times_tuRUvjQ(ComposeUnits.offsetMinus(longVal3, longVal2), floatVal)), floatVal2, ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
        }
    }

    private static final void drawWinningOverlay(DrawScope drawScope, BoardGameAnimator boardGameAnimator, long longVal, int idx, Function1 callback) {
        List winningCells = boardGameAnimator.getWinningCells();
        if (winningCells.size() >= 2) {
            float winAnimationProgress = boardGameAnimator.getWinAnimationProgress(longVal);
            float amount = winAnimationProgress * (float) (winningCells.size() - 1);
            long val = boardGameAnimator.getCurrentState().getTICTACTOE() == IrcMinigameType.HEX ? ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.9F) : colorForPlayer(idx);
            int index = 0;
            for (int i = CollectionsKt.getLastIndex(winningCells); index < i; index++) {
                float amount2 = RangesKt.coerceIn(amount - (float) index, 0.0F, 1.0F);
                long color = ComposeGraphics.colorWithAlpha(val, 0.25F);
                long val2 = ComposeUnits.offsetUnbox((Offset) callback.invoke(winningCells.get(index)));
                long val3 = ComposeUnits.offsetUnbox((Offset) callback.invoke(winningCells.get(index + 1)));
                byte sizeDp = 10;
                drawAnimatedStrikeSegment(drawScope, color, val2, val3, amount2, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)));
                val2 = ComposeUnits.offsetUnbox((Offset) callback.invoke(winningCells.get(index)));
                val3 = ComposeUnits.offsetUnbox((Offset) callback.invoke(winningCells.get(index + 1)));
                sizeDp = 3;
                drawAnimatedStrikeSegment(drawScope, val, val2, val3, amount2, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)));
            }
        }
    }

    private static final long readFrameTimeMs(MutableLongState mutableLongState) {
        LongState longState = mutableLongState;
        return longState.getLongValue();
    }

    private static final void writeFrameTimeMs(MutableLongState mutableLongState, long longVal) {
        mutableLongState.setLongValue(longVal);
    }

    public static final Unit drawActiveBoard(DuelSessionManager.View view, BoardGameAnimator boardGameAnimator, long longVal, long longVal2, long longVal3, long longVal4, MutableLongState mutableLongState, DrawScope drawScope) {
        switch(view.getGame()) {
            case DOTS_AND_BOXES:
                drawConnectFourBoard(drawScope, boardGameAnimator.getCurrentState(), longVal, longVal2, boardGameAnimator, readFrameTimeMs(mutableLongState));
                break;
            case HEX:
                drawHexBoard(drawScope, boardGameAnimator.getCurrentState(), longVal, longVal3, boardGameAnimator, readFrameTimeMs(mutableLongState));
                break;
            default:
                drawSquareGridBoard(drawScope, boardGameAnimator.getCurrentState(), view.canMove(), longVal, longVal3, longVal4, boardGameAnimator, readFrameTimeMs(mutableLongState));
        }
        return Unit.INSTANCE;
    }

    public static final Unit recomposeBoardCanvas(DuelSessionManager.View view, DuelMatchState duelMatchState, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderBoardCanvas(view, duelMatchState, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Offset gridCellCenter(IrcMinigameType ircMinigameType, float floatVal, float floatVal2, int idx) {
        float amount = ((float) (idx % ircMinigameType.getCount()) + 0.5F) * floatVal;
        float amount2 = ((float) (idx / ircMinigameType.getCount()) + 0.5F) * floatVal2;
        long val = (long) Float.floatToRawIntBits(amount);
        long val2 = (long) Float.floatToRawIntBits(amount2);
        return ComposeUnits.offsetBox(ComposeUnits.offset(val << 32 | val2 & 4294967295L));
    }

    public static final Offset hexCellCenter(BoardGameCanvas.HexGridLayout hexGridLayout, IrcMinigameType ircMinigameType, int idx) {
        return ComposeUnits.offsetBox(hexGridLayout.getCellCenter(idx / ircMinigameType.getCount(), idx % ircMinigameType.getCount()));
    }

    public static final void writeFrameTimeMsBridge(MutableLongState mutableLongState, long longVal) {
        writeFrameTimeMs(mutableLongState, longVal);
    }

    public static final long readFrameTimeMsBridge(MutableLongState mutableLongState) {
        return readFrameTimeMs(mutableLongState);
    }

    public static final class BoardTapHandler implements PointerInputEventHandler {

        public final DuelSessionManager.View sessionState;

        public final DuelMatchState boardState;

        public final Function1 onCellSelected;

        public BoardTapHandler(DuelSessionManager.View sessionState2, DuelMatchState boardState2, Function1 onCellSelected2) {
            this.sessionState = sessionState2;
            this.boardState = boardState2;
            this.onCellSelected = onCellSelected2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> BoardGameCanvas.BoardTapHandler.handleBoardTap(this.sessionState, pointerInputScope, this.boardState, this.onCellSelected, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit handleBoardTap(DuelSessionManager.View view, PointerInputScope pointerInputScope, DuelMatchState duelMatchState, Function1 callback, Offset offset) {
            if (!view.canMove()) {
                return Unit.INSTANCE;
            } else {
                Integer intVal;
                switch(view.getGame()) {
                    case DOTS_AND_BOXES:
                        IrcMinigameType game = view.getGame();
                        long val = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        boolean flag = false;
                        boolean matched = false;
                        float amount = (float) ((int) (val >> 32));
                        val = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        flag = false;
                        matched = false;
                        intVal = new BoardGameCanvas.DotsAndBoxesLayout(game, amount, (float) ((int) (val & 4294967295L))).hitTestEdge(ComposeUnits.offsetUnbox(offset));
                        break;
                    case HEX:
                        IrcMinigameType game2 = view.getGame();
                        long val2 = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        boolean matched2 = false;
                        boolean matched3 = false;
                        float amount2 = (float) ((int) (val2 >> 32));
                        val2 = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        matched2 = false;
                        matched3 = false;
                        intVal = new BoardGameCanvas.HexGridLayout(game2, amount2, (float) ((int) (val2 & 4294967295L))).hitTestCell(ComposeUnits.offsetUnbox(offset));
                        break;
                    default:
                        long val3 = ComposeUnits.offsetUnbox(offset);
                        boolean matched4 = false;
                        boolean matched5 = false;
                        int idx = (int) (val3 >> 32);
                        int index = 0;
                        if (Float.intBitsToFloat(idx) < 0.0F) {
                            return Unit.INSTANCE;
                        }
                        val3 = ComposeUnits.offsetUnbox(offset);
                        matched4 = false;
                        matched5 = false;
                        idx = (int) (val3 & 4294967295L);
                        index = 0;
                        if (Float.intBitsToFloat(idx) < 0.0F) {
                            return Unit.INSTANCE;
                        }
                        val3 = ComposeUnits.offsetUnbox(offset);
                        matched4 = false;
                        matched5 = false;
                        idx = (int) (val3 >> 32);
                        index = 0;
                        float amount3 = Float.intBitsToFloat(idx);
                        val3 = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        matched4 = false;
                        matched5 = false;
                        if (amount3 >= (float) ((int) (val3 >> 32))) {
                            return Unit.INSTANCE;
                        }
                        val3 = ComposeUnits.offsetUnbox(offset);
                        matched4 = false;
                        matched5 = false;
                        idx = (int) (val3 & 4294967295L);
                        index = 0;
                        float amount4 = Float.intBitsToFloat(idx);
                        val3 = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        matched4 = false;
                        matched5 = false;
                        if (amount4 >= (float) ((int) (val3 & 4294967295L))) {
                            return Unit.INSTANCE;
                        }
                        long val4 = ComposeUnits.offsetUnbox(offset);
                        boolean matched6 = false;
                        boolean matched7 = false;
                        index = (int) (val4 >> 32);
                        int index2 = 0;
                        float amount5 = Float.intBitsToFloat(index);
                        val4 = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        matched6 = false;
                        matched7 = false;
                        int index3 = (int) (amount5 / (float) ((int) (val4 >> 32)) * (float) view.getGame().getCount());
                        long val5 = ComposeUnits.offsetUnbox(offset);
                        boolean matched8 = false;
                        boolean matched9 = false;
                        index2 = (int) (val5 & 4294967295L);
                        boolean matched10 = false;
                        float amount6 = Float.intBitsToFloat(index2);
                        long val6 = ComposeInteraction.pointerScopeSize(pointerInputScope);
                        matched8 = false;
                        matched9 = false;
                        int index4 = (int) (amount6 / (float) ((int) (val6 & 4294967295L)) * (float) view.getGame().getCountPrimary());
                        intVal = view.getGame() == IrcMinigameType.CONNECT_FOUR ? index3 : index4 * view.getGame().getCount() + index3;
                }
                Integer intVal2 = intVal;
                if (intVal2 != null && duelMatchState.isCount(intVal2)) {
                    callback.invoke(intVal2);
                }
                return Unit.INSTANCE;
            }
        }

        
    }

    public static final class BoardAnimationLoop extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object spilledScope;

        public int label;

        public final BoardGameAnimator animationTracker;

        public final DuelMatchState boardState;

        public final DuelSessionManager.View sessionState;

        public final MutableLongState frameTimeMsState;

        public BoardAnimationLoop(BoardGameAnimator animationTracker2, DuelMatchState boardState2, DuelSessionManager.View sessionState2, MutableLongState frameTimeMsState2, Continuation continuation) {
            super(2, continuation);
            this.animationTracker = animationTracker2;
            this.boardState = boardState2;
            this.sessionState = sessionState2;
            this.frameTimeMsState = frameTimeMsState2;
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    BoardGameCanvas.writeFrameTimeMsBridge(this.frameTimeMsState, System.nanoTime() / (long) 1000000);
                    this.animationTracker.updateState(this.boardState, this.sessionState.getAnimatedPly() == this.boardState.getCount(), BoardGameCanvas.readFrameTimeMsBridge(this.frameTimeMsState));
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
                Function1 callback = number -> BoardGameCanvas.BoardAnimationLoop.nanosToMillis(KotlinReflectBridge.unboxLong(number));
                Continuation continuation = this;
                this.spilledScope = frameTimeMsState2;
                this.label = 1;
                callback = (Function1) MonotonicFrameClockKt.withFrameNanos(callback, continuation);
                if (callback == coroutineSuspended) {
                    return coroutineSuspended;
                }
                BoardGameCanvas.writeFrameTimeMsBridge(frameTimeMsState2, KotlinReflectBridge.unboxLong(callback));
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new BoardGameCanvas.BoardAnimationLoop(this.animationTracker, this.boardState, this.sessionState, this.frameTimeMsState, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((BoardGameCanvas.BoardAnimationLoop) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final long nanosToMillis(long longVal) {
            return longVal / (long) 1000000;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    

   public final static class DotsAndBoxesLayout {
      public final IrcMinigameType boardSpec;
      public final float paddingPx;
      public final float cellWidthPx;
      public final float cellHeightPx;
      public final int horizontalEdgeCount;

      public DotsAndBoxesLayout(IrcMinigameType boardSpec2, float floatVal, float floatVal2) {
         this.boardSpec = boardSpec2;
         this.paddingPx = Math.min(floatVal, floatVal2) * 0.05F;
         this.cellWidthPx = (floatVal - this.paddingPx * (float)2) / (float)this.boardSpec.getCount();
         this.cellHeightPx = (floatVal2 - this.paddingPx * (float)2) / (float)this.boardSpec.getCountPrimary();
         this.horizontalEdgeCount = this.boardSpec.getCount() * (this.boardSpec.getCountPrimary() + 1);
      }

      public final long getDotOffset(int idx, int index) {
         float amount = this.paddingPx + (float)index * this.cellWidthPx;
         float amount2 = this.paddingPx + (float)idx * this.cellHeightPx;
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
         return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
      }

      public final Pair getEdgeEndpoints(int idx) {
         Pair pair;
         if (idx < this.horizontalEdgeCount) {
            int index = idx / this.boardSpec.getCount();
            int index2 = idx % this.boardSpec.getCount();
            pair = TuplesKt.to(
               ComposeUnits.offsetBox(this.getDotOffset(index, index2)), ComposeUnits.offsetBox(this.getDotOffset(index, index2 + 1))
            );
         } else {
            int index3 = idx - this.horizontalEdgeCount;
            int index4 = index3 / (this.boardSpec.getCount() + 1);
            int index5 = index3 % (this.boardSpec.getCount() + 1);
            pair = TuplesKt.to(
               ComposeUnits.offsetBox(this.getDotOffset(index4, index5)), ComposeUnits.offsetBox(this.getDotOffset(index4 + 1, index5))
            );
         }

         return pair;
      }

      public final Integer hitTestEdge(long longVal) {
         Iterable iterable = RangesKt.until(0, this.boardSpec.getCountAlt());
         Iterator it = iterable.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = (Integer)item;
            } else {
               int idx = ((Number)item).intValue();
               int index = 0;
               float amount = this.distanceToSegment(longVal, this.getEdgeEndpoints(idx));

               do {
                  Object item2 = it.next();
                  index = ((Number)item2).intValue();
                  float amount2 = this.distanceToSegment(longVal, this.getEdgeEndpoints(index));
                  if (Float.compare(amount, amount2) > 0) {
                     item = item2;
                     amount = amount2;
                  }
               } while (it.hasNext());

               obj = (Integer)item;
            }
         }

         if (obj != null) {
            int index2 = ((Number)(obj)).intValue();
            Integer intVal = index2;
            int index3 = intVal.intValue();
            return this.distanceToSegment(longVal, this.getEdgeEndpoints(index3)) <= Math.min(this.cellWidthPx, this.cellHeightPx) * 0.22F ? intVal : null;
         } else {
            return null;
         }
      }

      private float distanceToSegment(long longVal, Pair pair) {
         long val = ComposeUnits.offsetUnbox((Offset)pair.component1());
         long val2 = ComposeUnits.offsetUnbox((Offset)pair.component2());
         long val3 = ComposeUnits.offsetMinus(val2, val);
         long val4 = ComposeUnits.offsetMinus(longVal, val);
         int idx = (int)(val4 >> 32);
         float amount = Float.intBitsToFloat(idx);
         idx = (int)(val3 >> 32);
         amount *= Float.intBitsToFloat(idx);
         val4 = ComposeUnits.offsetMinus(longVal, val);
         idx = (int)(val4 & 4294967295L);
         float amount2 = Float.intBitsToFloat(idx);
         idx = (int)(val3 & 4294967295L);
         float amount3 = (amount + amount2 * Float.intBitsToFloat(idx)) / ComposeTextUnitReflectBridge.Offset_getDistanceSquared_impl(val3);
         return ComposeTextUnitReflectBridge.Offset_getDistance_impl(
            ComposeUnits.offsetMinus(longVal, ComposeUnits.offsetPlus(val, ComposeTextUnitReflectBridge.Offset_times_tuRUvjQ(val3, RangesKt.coerceIn(amount3, 0.0F, 1.0F))))
         );
      }
   }

   public final static class HexGridLayout {
      public final IrcMinigameType boardSpec;
      public final float sqrtThree;
      public final float hexRadiusPx;
      public final long boardOriginOffset;

      public HexGridLayout(IrcMinigameType boardSpec2, float floatVal, float floatVal2) {
         this.boardSpec = boardSpec2;
         this.sqrtThree = (float)Math.sqrt((double)3.0F);
         this.hexRadiusPx = Math.min(
            floatVal / (this.sqrtThree * ((float)this.boardSpec.getCount() + (float)(this.boardSpec.getCountPrimary() - 1) * 0.5F) + 1.0F),
            floatVal2 / (2.0F + 1.5F * (float)(this.boardSpec.getCountPrimary() - 1) + 1.0F)
         );
         float amount = (floatVal - this.sqrtThree * this.hexRadiusPx * ((float)this.boardSpec.getCount() + (float)(this.boardSpec.getCountPrimary() - 1) * 0.5F)) / (float)2;
         float amount2 = (floatVal2 - this.hexRadiusPx * (2.0F + 1.5F * (float)(this.boardSpec.getCountPrimary() - 1))) / (float)2;
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
         this.boardOriginOffset = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
      }

      public final long getCellCenter(int idx, int index) {
         long boardOriginOffset2 = this.boardOriginOffset;
         float amount = this.sqrtThree * this.hexRadiusPx * (0.5F + (float)index + (float)idx * 0.5F);
         float amount2 = this.hexRadiusPx * (1.0F + (float)idx * 1.5F);
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
         return ComposeUnits.offsetPlus(boardOriginOffset2, ComposeUnits.offset(val << 32 | val2 & 4294967295L));
      }

      public final List getCellVertices(int idx, int offset) {
         long cellCenter = this.getCellCenter(idx, offset);
         Iterable iterable = RangesKt.until(0, 6);
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int index = ((IntIterator)it).nextInt();
            double value = Math.toRadians((double)index * 60.0 - 30.0);
            float amount = (float)Math.cos(value);
            float amount2 = (float)Math.sin(value);
            long val = (long)Float.floatToRawIntBits(amount);
            long val2 = (long)Float.floatToRawIntBits(amount2);
            list.add(
               ComposeUnits.offsetBox(ComposeUnits.offsetPlus(cellCenter, ComposeTextUnitReflectBridge.Offset_times_tuRUvjQ(ComposeUnits.offset(val << 32 | val2 & 4294967295L), this.hexRadiusPx)))
            );
         }

         return (List)list;
      }

      public final Integer hitTestCell(long longVal) {
         Iterable iterable = RangesKt.until(0, this.boardSpec.getCountAlt());
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            int idx = ((Number)item).intValue();
            long val = ComposeUnits.offsetMinus(longVal, this.getCellCenter(idx / this.boardSpec.getCount(), idx % this.boardSpec.getCount()));
            int index = (int)(val >> 32);
            int index2 = 0;
            float amount = Math.abs(Float.intBitsToFloat(index));
            index2 = (int)(val & 4294967295L);
            float amount2 = Math.abs(Float.intBitsToFloat(index2));
            if (amount <= this.sqrtThree * this.hexRadiusPx / (float)2 && amount2 <= this.hexRadiusPx && this.sqrtThree * amount2 + amount <= this.sqrtThree * this.hexRadiusPx) {
               obj = item;
               break;
            }
         }

         return (Integer)obj;
      }
   }
}
