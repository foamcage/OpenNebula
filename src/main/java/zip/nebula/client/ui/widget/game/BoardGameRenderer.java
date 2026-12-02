package zip.nebula.client.ui.widget.game;

import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathFillType;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.graphics.drawscope.Stroke;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.misc.duel.DuelMatchState;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.BoardGameAnimator;
import zip.nebula.client.ui.widget.core.BoardGameCanvas;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class BoardGameRenderer {

    private static final List<Pair<Integer, Integer>> HEX_NEIGHBOR_DIRS = List.of(
        TuplesKt.to(0, 1),
        TuplesKt.to(1, 0),
        TuplesKt.to(1, -1),
        TuplesKt.to(0, -1),
        TuplesKt.to(-1, 0),
        TuplesKt.to(-1, 1)
    );

    private BoardGameRenderer() {
    }

    public static void drawSquareGridBoard(
        DrawScope drawScope,
        DuelMatchState matchState,
        boolean canMove,
        long lineColor,
        long cellBgColor,
        long maskColor,
        BoardGameAnimator animator,
        long frameTimeMs
    ) {
        IrcMinigameType gameType = matchState.getTICTACTOE();
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float cellW = BoardGameLayouts.unpackX(scopeSize) / (float) gameType.getCount();
        float cellH = BoardGameLayouts.unpackY(scopeSize) / (float) gameType.getCountPrimary();
        float pieceRadius = Math.min(cellW, cellH) * 0.34F;
        for (int row = 0; row < gameType.getCountPrimary(); row++) {
            for (int col = 0; col < gameType.getCount(); col++) {
                drawSquareGridCell(
                    drawScope, matchState, gameType, canMove, cellBgColor, animator,
                    frameTimeMs, row, col, cellW, cellH, pieceRadius
                );
            }
        }
        if (gameType == IrcMinigameType.CONNECT_FOUR) {
            drawConnectFourDiscs(drawScope, matchState, gameType, animator, frameTimeMs, cellW, cellH, pieceRadius);
            drawConnectFourOverlay(drawScope, gameType, lineColor, maskColor, cellW, cellH, pieceRadius);
        }
        if (gameType == IrcMinigameType.TIC_TAC_TOE || gameType == IrcMinigameType.REVERSI) {
            drawGridLines(drawScope, gameType, lineColor, cellW, cellH);
        }
        drawWinningOverlay(
            drawScope,
            animator,
            frameTimeMs,
            matchState.getCountSecondary(),
            number -> BoardGameCanvas.gridCellCenter(gameType, cellW, cellH, KotlinReflectBridge.unboxInt(number))
        );
    }

    private static void drawSquareGridCell(
        DrawScope drawScope,
        DuelMatchState matchState,
        IrcMinigameType gameType,
        boolean canMove,
        long cellBgColor,
        BoardGameAnimator animator,
        long frameTimeMs,
        int row,
        int col,
        float cellW,
        float cellH,
        float radius
    ) {
        long center = BoardGameLayouts.packOffset(((float) col + 0.5F) * cellW, ((float) row + 0.5F) * cellH);
        int owner = matchState.resolveCount(row, col);
        int cellIdx = row * gameType.getCount() + col;
        BoardGameAnimator.CellChange anim = animator.getCellAnimation(cellIdx);
        float progress = anim != null ? anim.getProgress(frameTimeMs) : 1.0F;
        if (gameType == IrcMinigameType.TIC_TAC_TOE) {
            drawTicTacToeMark(drawScope, owner, BoardGameCanvas.colorForPlayer(owner), center, radius, progress);
            return;
        }
        ComposeGraphics.drawCircle(drawScope, cellBgColor, radius, center, 0.0F, null, null, 0, 120);
        if (owner != 0 && gameType != IrcMinigameType.CONNECT_FOUR) {
            drawDiscPiece(drawScope, gameType, owner, anim, progress, radius, center);
        }
        if (gameType == IrcMinigameType.REVERSI && canMove && matchState.isCount(cellIdx)) {
            long hintColor = ComposeGraphics.colorWithAlpha(
                BoardGameCanvas.colorForPlayer(matchState.getCountPrimary()), 0.6F
            );
            ComposeGraphics.drawCircle(drawScope, hintColor, radius * 0.25F, center, 0.0F, null, null, 0, 120);
        }
    }

    private static void drawTicTacToeMark(
        DrawScope drawScope, int owner, long color, long center, float radius, float progress
    ) {
        float strokePx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(4.0F));
        if (owner == 1) {
            long diagOffset = BoardGameLayouts.packOffset(radius, radius);
            drawAnimatedStrikeSegment(
                drawScope, color,
                ComposeUnits.offsetMinus(center, diagOffset),
                ComposeUnits.offsetPlus(center, diagOffset),
                RangesKt.coerceAtMost(progress * 2.0F, 1.0F),
                strokePx
            );
            long antiStart = ComposeUnits.offsetPlus(center, BoardGameLayouts.packOffset(radius, -radius));
            long antiEnd = ComposeUnits.offsetPlus(center, BoardGameLayouts.packOffset(-radius, radius));
            drawAnimatedStrikeSegment(
                drawScope, color, antiStart, antiEnd,
                RangesKt.coerceAtLeast(progress * 2.0F - 1.0F, 0.0F),
                strokePx
            );
        } else if (owner == 2) {
            long topLeft = ComposeUnits.offsetMinus(center, BoardGameLayouts.packOffset(radius, radius));
            long arcSize = BoardGameLayouts.packSize(radius * 2.0F, radius * 2.0F);
            Stroke stroke = KotlinReflectBridge.newSynthetic(
                Stroke.class,
                "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                strokePx, 0.0F, ComposeGraphics.strokeCapRound(), 0, null, 26, null
            );
            ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(
                drawScope, color, -90.0F, 360.0F * progress, false, topLeft, arcSize,
                0.0F, stroke, null, 0, 832, null
            );
        }
    }

    private static void drawDiscPiece(
        DrawScope drawScope,
        IrcMinigameType gameType,
        int owner,
        BoardGameAnimator.CellChange anim,
        float progress,
        float radius,
        long center
    ) {
        if (gameType == IrcMinigameType.REVERSI && anim != null && anim.getFromValue() != 0) {
            int activePlayer = progress < 0.5F ? anim.getFromValue() : anim.getToValue();
            long flipColor = BoardGameCanvas.colorForPlayer(activePlayer);
            float scaleX = RangesKt.coerceAtLeast(Math.abs((float) Math.cos((double) progress * Math.PI)), 0.015F);
            DrawContext ctx = drawScope.getDrawContext();
            long savedSize = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(ctx);
            ctx.getCanvas().save();
            try {
                ComposeGraphicsReflectBridge.DrawTransform_scale_0AR0LA0(ctx.getTransform(), scaleX, 1.0F, center);
                ComposeGraphics.drawCircle(drawScope, flipColor, radius, center, 0.0F, null, null, 0, 120);
            } finally {
                ctx.getCanvas().restore();
                ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(ctx, savedSize);
            }
        } else {
            long pieceColor = BoardGameCanvas.colorForPlayer(owner);
            float easedRadius = radius * BoardGameAnimator.COMPANION.easeOutBack(progress);
            ComposeGraphics.drawCircle(drawScope, pieceColor, easedRadius, center, 0.0F, null, null, 0, 120);
        }
    }

    private static void drawConnectFourDiscs(
        DrawScope drawScope,
        DuelMatchState matchState,
        IrcMinigameType gameType,
        BoardGameAnimator animator,
        long frameTimeMs,
        float cellW,
        float cellH,
        float radius
    ) {
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float widthPx = BoardGameLayouts.unpackX(scopeSize);
        float heightPx = BoardGameLayouts.unpackY(scopeSize);
        int intersectOp = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
        DrawContext ctx = drawScope.getDrawContext();
        long savedSize = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(ctx);
        ctx.getCanvas().save();
        try {
            DrawTransform transform = ctx.getTransform();
            ComposeGraphicsReflectBridge.DrawTransform_clipRect_N_I0leg(transform, 0.0F, 0.0F, widthPx, heightPx, intersectOp);
            for (int row = 0; row < gameType.getCountPrimary(); row++) {
                for (int col = 0; col < gameType.getCount(); col++) {
                    int owner = matchState.resolveCount(row, col);
                    if (owner == 0) {
                        continue;
                    }
                    BoardGameAnimator.CellChange anim = animator.getCellAnimation(row * gameType.getCount() + col);
                    float progress = anim != null ? anim.getProgress(frameTimeMs) : 1.0F;
                    float targetY = ((float) row + 0.5F) * cellH;
                    float curY = -radius + (targetY + radius) * BoardGameAnimator.COMPANION.easeDropBounce(progress);
                    long center = BoardGameLayouts.packOffset(((float) col + 0.5F) * cellW, curY);
                    ComposeGraphics.drawCircle(
                        drawScope, BoardGameCanvas.colorForPlayer(owner), radius, center, 0.0F, null, null, 0, 120
                    );
                }
            }
        } finally {
            ctx.getCanvas().restore();
            ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(ctx, savedSize);
        }
    }

    private static void drawConnectFourOverlay(
        DrawScope drawScope,
        IrcMinigameType gameType,
        long ringColor,
        long maskColor,
        float cellW,
        float cellH,
        float radius
    ) {
        Path maskPath = Path_nonAndroidKt.Path();
        ComposeGraphicsReflectBridge.Path_setFillType_oQ8Xj4U(
            maskPath, ComposeGraphicsReflectBridge.PathFillType$Companion_getEvenOdd_Rg_k1Os(PathFillType.Companion)
        );
        ComposeGraphicsReflectBridge.Path_addRect$default(
            maskPath,
            ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(ComposeUnits.offsetZero(), ComposeGraphics.drawScopeSize(drawScope)),
            null, 2, null
        );
        long holeDiameter = BoardGameLayouts.packSize(radius * 2.0F, radius * 2.0F);
        long radiusVec = BoardGameLayouts.packOffset(radius, radius);
        for (int row = 0; row < gameType.getCountPrimary(); row++) {
            for (int col = 0; col < gameType.getCount(); col++) {
                long center = BoardGameLayouts.packOffset(((float) col + 0.5F) * cellW, ((float) row + 0.5F) * cellH);
                long topLeft = ComposeUnits.offsetMinus(center, radiusVec);
                ComposeGraphicsReflectBridge.Path_addOval$default(
                    maskPath, ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(topLeft, holeDiameter), null, 2, null
                );
            }
        }
        ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(
            drawScope, maskPath, maskColor, 0.0F, null, null, 0, 60, null
        );
        Stroke ringStroke = KotlinReflectBridge.newSynthetic(
            Stroke.class,
            "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F)), 0.0F, 0, 0, null, 30, null
        );
        for (int row = 0; row < gameType.getCountPrimary(); row++) {
            for (int col = 0; col < gameType.getCount(); col++) {
                long center = BoardGameLayouts.packOffset(((float) col + 0.5F) * cellW, ((float) row + 0.5F) * cellH);
                ComposeGraphics.drawCircle(drawScope, ringColor, radius, center, 0.0F, ringStroke, null, 0, 104);
            }
        }
    }

    private static void drawGridLines(
        DrawScope drawScope, IrcMinigameType gameType, long lineColor, float cellW, float cellH
    ) {
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float widthPx = BoardGameLayouts.unpackX(scopeSize);
        float heightPx = BoardGameLayouts.unpackY(scopeSize);
        float linePx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F));
        for (int col = 1; col < gameType.getCount(); col++) {
            float x = (float) col * cellW;
            ComposeGraphics.drawLine(
                drawScope, lineColor,
                BoardGameLayouts.packOffset(x, 0.0F),
                BoardGameLayouts.packOffset(x, heightPx),
                linePx, 0, null, 0.0F, null, 0, 496
            );
        }
        for (int row = 1; row < gameType.getCountPrimary(); row++) {
            float y = (float) row * cellH;
            ComposeGraphics.drawLine(
                drawScope, lineColor,
                BoardGameLayouts.packOffset(0.0F, y),
                BoardGameLayouts.packOffset(widthPx, y),
                linePx, 0, null, 0.0F, null, 0, 496
            );
        }
    }

    public static void drawDotsAndBoxesBoard(
        DrawScope drawScope,
        DuelMatchState matchState,
        long inactiveEdgeColor,
        long dotColor,
        BoardGameAnimator animator,
        long frameTimeMs
    ) {
        IrcMinigameType gameType = matchState.getTICTACTOE();
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        BoardGameLayouts.DotsAndBoxesLayout layout = new BoardGameLayouts.DotsAndBoxesLayout(
            gameType, BoardGameLayouts.unpackX(scopeSize), BoardGameLayouts.unpackY(scopeSize)
        );
        drawDotsAndBoxesCells(drawScope, matchState, gameType, layout, animator, frameTimeMs);
        drawDotsAndBoxesEdgesAndDots(drawScope, matchState, gameType, layout, inactiveEdgeColor, dotColor, animator, frameTimeMs);
    }

    private static void drawDotsAndBoxesCells(
        DrawScope drawScope,
        DuelMatchState matchState,
        IrcMinigameType gameType,
        BoardGameLayouts.DotsAndBoxesLayout layout,
        BoardGameAnimator animator,
        long frameTimeMs
    ) {
        float baseDotRadius = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(3.0F));
        for (int row = 0; row < gameType.getCountPrimary(); row++) {
            for (int col = 0; col < gameType.getCount(); col++) {
                int owner = matchState.resolveCount(row, col);
                if (owner == 0) {
                    continue;
                }
                long topLeft = layout.getDotOffset(row, col);
                long bottomRight = layout.getDotOffset(row + 1, col + 1);
                BoardGameAnimator.CellChange anim = animator.getCellAnimation(row * gameType.getCount() + col);
                float progress = anim != null ? anim.getProgress(frameTimeMs) : 1.0F;
                long fillColor = ComposeGraphics.colorWithAlpha(BoardGameCanvas.colorForPlayer(owner), 0.3F * progress);
                float boxW = BoardGameLayouts.unpackX(bottomRight) - BoardGameLayouts.unpackX(topLeft);
                float boxH = BoardGameLayouts.unpackY(bottomRight) - BoardGameLayouts.unpackY(topLeft);
                ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(
                    drawScope, fillColor, topLeft, BoardGameLayouts.packSize(boxW, boxH), 0.0F, null, null, 0, 120, null
                );
                long center = ComposeTextUnitReflectBridge.Offset_div_tuRUvjQ(
                    ComposeUnits.offsetPlus(topLeft, bottomRight), 2.0F
                );
                ComposeGraphics.drawCircle(
                    drawScope,
                    BoardGameCanvas.colorForPlayer(owner),
                    baseDotRadius * BoardGameAnimator.COMPANION.easeOutBack(progress),
                    center, 0.0F, null, null, 0, 120
                );
            }
        }
    }

    private static void drawDotsAndBoxesEdgesAndDots(
        DrawScope drawScope,
        DuelMatchState matchState,
        IrcMinigameType gameType,
        BoardGameLayouts.DotsAndBoxesLayout layout,
        long inactiveEdgeColor,
        long dotColor,
        BoardGameAnimator animator,
        long frameTimeMs
    ) {
        float guideStroke = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(2.0F));
        float activeStroke = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(3.0F));
        for (int edgeIdx = 0; edgeIdx < gameType.getCountAlt(); edgeIdx++) {
            Pair endpoints = layout.getEdgeEndpoints(edgeIdx);
            long start = ComposeUnits.offsetUnbox((Offset) endpoints.component1());
            long end = ComposeUnits.offsetUnbox((Offset) endpoints.component2());
            ComposeGraphics.drawLine(
                drawScope, inactiveEdgeColor, start, end, guideStroke,
                ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480
            );
            int owner = matchState.resolveCountPrimary(edgeIdx);
            if (owner != 0) {
                BoardGameAnimator.CellChange edgeAnim = animator.getEdgeAnimation(edgeIdx);
                float progress = edgeAnim != null ? edgeAnim.getProgress(frameTimeMs) : 1.0F;
                drawAnimatedStrikeSegment(
                    drawScope, BoardGameCanvas.colorForPlayer(owner), start, end, progress, activeStroke
                );
            }
        }
        float dotRadius = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(3.0F));
        for (int row = 0; row <= gameType.getCountPrimary(); row++) {
            for (int col = 0; col <= gameType.getCount(); col++) {
                ComposeGraphics.drawCircle(
                    drawScope, dotColor, dotRadius, layout.getDotOffset(row, col), 0.0F, null, null, 0, 120
                );
            }
        }
    }

    public static void drawHexBoard(
        DrawScope drawScope,
        DuelMatchState matchState,
        long borderColor,
        long cellFillColor,
        BoardGameAnimator animator,
        long frameTimeMs
    ) {
        IrcMinigameType gameType = matchState.getTICTACTOE();
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        BoardGameLayouts.HexGridLayout layout = new BoardGameLayouts.HexGridLayout(
            gameType, BoardGameLayouts.unpackX(scopeSize), BoardGameLayouts.unpackY(scopeSize)
        );
        Stroke hexStroke = KotlinReflectBridge.newSynthetic(
            Stroke.class,
            "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F)), 0.0F, 0, 0, null, 30, null
        );
        for (int row = 0; row < gameType.getCountPrimary(); row++) {
            for (int col = 0; col < gameType.getCount(); col++) {
                drawHexCell(
                    drawScope, matchState, gameType, layout, hexStroke,
                    borderColor, cellFillColor, animator, frameTimeMs, row, col
                );
            }
        }
        drawWinningOverlay(
            drawScope,
            animator,
            frameTimeMs,
            matchState.getCountSecondary(),
            number -> BoardGameCanvas.hexCellCenter(layout, gameType, KotlinReflectBridge.unboxInt(number))
        );
    }

    private static void drawHexCell(
        DrawScope drawScope,
        DuelMatchState matchState,
        IrcMinigameType gameType,
        BoardGameLayouts.HexGridLayout layout,
        Stroke hexStroke,
        long borderColor,
        long cellFillColor,
        BoardGameAnimator animator,
        long frameTimeMs,
        int row,
        int col
    ) {
        List<Offset> vertices = layout.getCellVertices(row, col);
        Path hexPath = buildHexPath(vertices);
        ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(
            drawScope, hexPath, cellFillColor, 0.0F, null, null, 0, 60, null
        );
        int owner = matchState.resolveCount(row, col);
        if (owner != 0) {
            BoardGameAnimator.CellChange anim = animator.getCellAnimation(row * gameType.getCount() + col);
            float progress = anim != null ? anim.getProgress(frameTimeMs) : 1.0F;
            float scale = 0.6F + 0.4F * BoardGameAnimator.COMPANION.easeOutBack(progress);
            long cellCenter = layout.getCellCenter(row, col);
            DrawContext ctx = drawScope.getDrawContext();
            long savedSize = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(ctx);
            ctx.getCanvas().save();
            try {
                ComposeGraphicsReflectBridge.DrawTransform_scale_0AR0LA0(ctx.getTransform(), scale, scale, cellCenter);
                long playerFill = ComposeGraphics.colorWithAlpha(BoardGameCanvas.colorForPlayer(owner), progress);
                ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(
                    drawScope, hexPath, playerFill, 0.0F, null, null, 0, 60, null
                );
            } finally {
                ctx.getCanvas().restore();
                ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(ctx, savedSize);
            }
        }
        ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(
            drawScope, hexPath, borderColor, 0.0F, hexStroke, null, 0, 52, null
        );
        drawHexGoalBorders(drawScope, gameType, vertices, row, col);
    }

    private static Path buildHexPath(List<Offset> vertices) {
        Path path = Path_nonAndroidKt.Path();
        long first = ComposeUnits.offsetUnbox(CollectionsKt.first(vertices));
        path.moveTo(BoardGameLayouts.unpackX(first), BoardGameLayouts.unpackY(first));
        for (Offset vertex : CollectionsKt.drop(vertices, 1)) {
            long unpacked = ComposeUnits.offsetUnbox(vertex);
            path.lineTo(BoardGameLayouts.unpackX(unpacked), BoardGameLayouts.unpackY(unpacked));
        }
        path.close();
        return path;
    }

    private static void drawHexGoalBorders(
        DrawScope drawScope, IrcMinigameType gameType, List<Offset> vertices, int row, int col
    ) {
        float goalStroke = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(3.0F));
        int rows = gameType.getCountPrimary();
        int cols = gameType.getCount();
        for (int side = 0; side < HEX_NEIGHBOR_DIRS.size(); side++) {
            Pair<Integer, Integer> dir = HEX_NEIGHBOR_DIRS.get(side);
            int nextRow = row + dir.component1();
            int nextCol = col + dir.component2();
            long goalColor;
            if (nextRow < 0 || nextRow >= rows) {
                goalColor = BoardGameCanvas.PLAYER_ONE_COLOR;
            } else if (nextCol < 0 || nextCol >= cols) {
                goalColor = BoardGameCanvas.PLAYER_TWO_COLOR;
            } else {
                continue;
            }
            long edgeStart = ComposeUnits.offsetUnbox(vertices.get(side));
            long edgeEnd = ComposeUnits.offsetUnbox(vertices.get((side + 1) % 6));
            ComposeGraphics.drawLine(
                drawScope, goalColor, edgeStart, edgeEnd, goalStroke,
                ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480
            );
        }
    }

    public static void drawAnimatedStrikeSegment(
        DrawScope drawScope, long color, long start, long end, float progress, float strokeWidth
    ) {
        if (progress <= 0.0F) {
            return;
        }
        long currentEnd = ComposeUnits.offsetPlus(
            start,
            ComposeTextUnitReflectBridge.Offset_times_tuRUvjQ(ComposeUnits.offsetMinus(end, start), progress)
        );
        ComposeGraphics.drawLine(
            drawScope, color, start, currentEnd, strokeWidth,
            ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480
        );
    }

    public static void drawWinningOverlay(
        DrawScope drawScope, BoardGameAnimator animator, long frameTimeMs, int winnerId, Function1 centerResolver
    ) {
        List winningCells = animator.getWinningCells();
        if (winningCells.size() < 2) {
            return;
        }
        float winProgress = animator.getWinAnimationProgress(frameTimeMs);
        float scaledSpan = winProgress * (float) (winningCells.size() - 1);
        long lineColor = animator.getCurrentState().getTICTACTOE() == IrcMinigameType.HEX
            ? ComposeGraphics.colorWithAlpha(ComposeGraphics.colorWhite(), 0.9F)
            : BoardGameCanvas.colorForPlayer(winnerId);
        long glowColor = ComposeGraphics.colorWithAlpha(lineColor, 0.25F);
        float glowStroke = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(10.0F));
        float coreStroke = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(3.0F));
        for (int index = 0; index < CollectionsKt.getLastIndex(winningCells); index++) {
            float segProgress = RangesKt.coerceIn(scaledSpan - (float) index, 0.0F, 1.0F);
            long start = ComposeUnits.offsetUnbox((Offset) centerResolver.invoke(winningCells.get(index)));
            long end = ComposeUnits.offsetUnbox((Offset) centerResolver.invoke(winningCells.get(index + 1)));
            drawAnimatedStrikeSegment(drawScope, glowColor, start, end, segProgress, glowStroke);
            drawAnimatedStrikeSegment(drawScope, lineColor, start, end, segProgress, coreStroke);
        }
    }
}
