package zip.nebula.client.ui.widget.game;

import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.input.pointer.PointerInputScope;
import java.util.ArrayList;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.network.irc.IrcMinigameType;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;

public final class BoardGameLayouts {

    private BoardGameLayouts() {
    }

    public static long packOffset(float x, float y) {
        long rawX = (long) Float.floatToRawIntBits(x);
        long rawY = (long) Float.floatToRawIntBits(y);
        return ComposeUnits.offset(rawX << 32 | rawY & 0xFFFFFFFFL);
    }

    public static long packSize(float width, float height) {
        long rawW = (long) Float.floatToRawIntBits(width);
        long rawH = (long) Float.floatToRawIntBits(height);
        return ComposeUnits.sizeRaw(rawW << 32 | rawH & 0xFFFFFFFFL);
    }

    public static float unpackX(long packed) {
        return Float.intBitsToFloat((int) (packed >> 32));
    }

    public static float unpackY(long packed) {
        return Float.intBitsToFloat((int) (packed & 0xFFFFFFFFL));
    }

    public static Integer resolveTappedCellOrEdge(
        DuelSessionManager.View view, PointerInputScope pointerInputScope, Offset offset
    ) {
        long scopeSize = ComposeInteraction.pointerScopeSize(pointerInputScope);
        float widthPx = (float) ((int) (scopeSize >> 32));
        float heightPx = (float) ((int) (scopeSize & 0xFFFFFFFFL));
        long rawTap = ComposeUnits.offsetUnbox(offset);
        return switch (view.getGame()) {
            case DOTS_AND_BOXES -> new DotsAndBoxesLayout(view.getGame(), widthPx, heightPx).hitTestEdge(rawTap);
            case HEX -> new HexGridLayout(view.getGame(), widthPx, heightPx).hitTestCell(rawTap);
            default -> hitTestSquareGrid(view.getGame(), widthPx, heightPx, rawTap);
        };
    }

    private static Integer hitTestSquareGrid(IrcMinigameType game, float widthPx, float heightPx, long rawTap) {
        float tapX = unpackX(rawTap);
        float tapY = unpackY(rawTap);
        if (tapX < 0.0F || tapY < 0.0F || tapX >= widthPx || tapY >= heightPx) {
            return null;
        }
        int col = (int) (tapX / widthPx * (float) game.getCount());
        int row = (int) (tapY / heightPx * (float) game.getCountPrimary());
        return game == IrcMinigameType.CONNECT_FOUR ? col : row * game.getCount() + col;
    }

    public static final class DotsAndBoxesLayout {

        public final IrcMinigameType boardSpec;

        public final float paddingPx;

        public final float cellWidthPx;

        public final float cellHeightPx;

        public final int horizontalEdgeCount;

        public DotsAndBoxesLayout(IrcMinigameType boardSpec2, float widthPx, float heightPx) {
            this.boardSpec = boardSpec2;
            this.paddingPx = Math.min(widthPx, heightPx) * 0.05F;
            this.cellWidthPx = (widthPx - this.paddingPx * 2.0F) / (float) this.boardSpec.getCount();
            this.cellHeightPx = (heightPx - this.paddingPx * 2.0F) / (float) this.boardSpec.getCountPrimary();
            this.horizontalEdgeCount = this.boardSpec.getCount() * (this.boardSpec.getCountPrimary() + 1);
        }

        public final long getDotOffset(int row, int col) {
            float x = this.paddingPx + (float) col * this.cellWidthPx;
            float y = this.paddingPx + (float) row * this.cellHeightPx;
            return packOffset(x, y);
        }

        public final Pair getEdgeEndpoints(int edgeIdx) {
            if (edgeIdx < this.horizontalEdgeCount) {
                int row = edgeIdx / this.boardSpec.getCount();
                int col = edgeIdx % this.boardSpec.getCount();
                return TuplesKt.to(
                    ComposeUnits.offsetBox(this.getDotOffset(row, col)),
                    ComposeUnits.offsetBox(this.getDotOffset(row, col + 1))
                );
            }
            int verticalIdx = edgeIdx - this.horizontalEdgeCount;
            int stride = this.boardSpec.getCount() + 1;
            int row = verticalIdx / stride;
            int col = verticalIdx % stride;
            return TuplesKt.to(
                ComposeUnits.offsetBox(this.getDotOffset(row, col)),
                ComposeUnits.offsetBox(this.getDotOffset(row + 1, col))
            );
        }

        public final Integer hitTestEdge(long tapOffset) {
            int totalEdges = this.boardSpec.getCountAlt();
            if (totalEdges <= 0) {
                return null;
            }
            int closestEdge = 0;
            float minDistance = this.distanceToSegment(tapOffset, this.getEdgeEndpoints(0));
            for (int edge = 1; edge < totalEdges; edge++) {
                float distance = this.distanceToSegment(tapOffset, this.getEdgeEndpoints(edge));
                if (Float.compare(minDistance, distance) > 0) {
                    minDistance = distance;
                    closestEdge = edge;
                }
            }
            float threshold = Math.min(this.cellWidthPx, this.cellHeightPx) * 0.22F;
            return minDistance <= threshold ? closestEdge : null;
        }

        private float distanceToSegment(long point, Pair endpoints) {
            long start = ComposeUnits.offsetUnbox((Offset) endpoints.component1());
            long end = ComposeUnits.offsetUnbox((Offset) endpoints.component2());
            long segVec = ComposeUnits.offsetMinus(end, start);
            long relPoint = ComposeUnits.offsetMinus(point, start);
            float dot = unpackX(relPoint) * unpackX(segVec) + unpackY(relPoint) * unpackY(segVec);
            float proj = dot / ComposeTextUnitReflectBridge.Offset_getDistanceSquared_impl(segVec);
            long closest = ComposeUnits.offsetPlus(
                start,
                ComposeTextUnitReflectBridge.Offset_times_tuRUvjQ(segVec, RangesKt.coerceIn(proj, 0.0F, 1.0F))
            );
            return ComposeTextUnitReflectBridge.Offset_getDistance_impl(ComposeUnits.offsetMinus(point, closest));
        }
    }

    public static final class HexGridLayout {

        public final IrcMinigameType boardSpec;

        public final float sqrtThree;

        public final float hexRadiusPx;

        public final long boardOriginOffset;

        public HexGridLayout(IrcMinigameType boardSpec2, float widthPx, float heightPx) {
            this.boardSpec = boardSpec2;
            this.sqrtThree = (float) Math.sqrt(3.0);
            float colSpan = (float) this.boardSpec.getCount() + (float) (this.boardSpec.getCountPrimary() - 1) * 0.5F;
            float rowSpan = 2.0F + 1.5F * (float) (this.boardSpec.getCountPrimary() - 1);
            this.hexRadiusPx = Math.min(
                widthPx / (this.sqrtThree * colSpan + 1.0F),
                heightPx / (rowSpan + 1.0F)
            );
            float originX = (widthPx - this.sqrtThree * this.hexRadiusPx * colSpan) / 2.0F;
            float originY = (heightPx - this.hexRadiusPx * rowSpan) / 2.0F;
            this.boardOriginOffset = packOffset(originX, originY);
        }

        public final long getCellCenter(int row, int col) {
            float dx = this.sqrtThree * this.hexRadiusPx * (0.5F + (float) col + (float) row * 0.5F);
            float dy = this.hexRadiusPx * (1.0F + (float) row * 1.5F);
            return ComposeUnits.offsetPlus(this.boardOriginOffset, packOffset(dx, dy));
        }

        public final List<Offset> getCellVertices(int row, int col) {
            long cellCenter = this.getCellCenter(row, col);
            List<Offset> vertices = new ArrayList<>(6);
            for (int corner = 0; corner < 6; corner++) {
                double radians = Math.toRadians((double) corner * 60.0 - 30.0);
                long unitVec = packOffset((float) Math.cos(radians), (float) Math.sin(radians));
                long cornerOffset = ComposeUnits.offsetPlus(
                    cellCenter,
                    ComposeTextUnitReflectBridge.Offset_times_tuRUvjQ(unitVec, this.hexRadiusPx)
                );
                vertices.add(ComposeUnits.offsetBox(cornerOffset));
            }
            return vertices;
        }

        public final Integer hitTestCell(long tapOffset) {
            int totalCells = this.boardSpec.getCountAlt();
            int cols = this.boardSpec.getCount();
            float halfWidth = this.sqrtThree * this.hexRadiusPx / 2.0F;
            float edgeBound = this.sqrtThree * this.hexRadiusPx;
            for (int cellIdx = 0; cellIdx < totalCells; cellIdx++) {
                long delta = ComposeUnits.offsetMinus(
                    tapOffset, this.getCellCenter(cellIdx / cols, cellIdx % cols)
                );
                float absX = Math.abs(unpackX(delta));
                float absY = Math.abs(unpackY(delta));
                if (absX <= halfWidth && absY <= this.hexRadiusPx && this.sqrtThree * absY + absX <= edgeBound) {
                    return cellIdx;
                }
            }
            return null;
        }
    }
}
