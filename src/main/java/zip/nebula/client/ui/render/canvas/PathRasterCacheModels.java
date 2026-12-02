package zip.nebula.client.ui.render.canvas;

public final class PathRasterCacheModels {
    private PathRasterCacheModels() {
    }

    public record StrokeSpec(float width, int cap, int join, float miter) {
    }

    public record CombinedKey(
        Object first,
        boolean firstInverted,
        Object second,
        boolean secondInverted,
        int dx,
        int dy,
        int left,
        int top,
        int width,
        int height
    ) {
    }

    public record RasterKey(
        PathGeometryKey content,
        float scaleX,
        float skewY,
        float skewX,
        float scaleY,
        float perspectiveX,
        float perspectiveY,
        float perspectiveW,
        float fractionX,
        float fractionY,
        StrokeSpec stroke,
        boolean evenOdd,
        float blurRadius,
        int clipLeft,
        int clipTop,
        int clipRight,
        int clipBottom
    ) {
        public boolean hasValidClip() {
            return this.clipRight > this.clipLeft;
        }
    }

    public record RasterBitmap(byte[] pixels, int originX, int originY, int width, int height) {
    }

    public static final class RasterMaskEntry {
        private final int left;
        private final int top;
        private final int width;
        private final int height;
        private byte[] alphaBytes;
        private long lastUsedFrame;

        public RasterMaskEntry(int left, int top, int width, int height, byte[] alphaBytes, long lastUsedFrame) {
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
            this.alphaBytes = alphaBytes;
            this.lastUsedFrame = lastUsedFrame;
        }

        public int getLeft() {
            return this.left;
        }

        public int getTop() {
            return this.top;
        }

        public int getWidth() {
            return this.width;
        }

        public int getHeight() {
            return this.height;
        }

        public byte[] getAlphaBytes() {
            return this.alphaBytes;
        }

        public void setAlphaBytes(byte[] alphaBytes) {
            this.alphaBytes = alphaBytes;
        }

        public long getLastUsedFrame() {
            return this.lastUsedFrame;
        }

        public void setLastUsedFrame(long lastUsedFrame) {
            this.lastUsedFrame = lastUsedFrame;
        }
    }

    public static final class AlphaBitmapEntry {
        private final RasterBitmap bitmap;
        private final long createdFrame;
        private long lastUsedFrame;

        public AlphaBitmapEntry(RasterBitmap bitmap, long createdFrame, long lastUsedFrame) {
            this.bitmap = bitmap;
            this.createdFrame = createdFrame;
            this.lastUsedFrame = lastUsedFrame;
        }

        public RasterBitmap getBitmap() {
            return this.bitmap;
        }

        public long getCreatedFrame() {
            return this.createdFrame;
        }

        public long getLastUsedFrame() {
            return this.lastUsedFrame;
        }

        public void setLastUsedFrame(long lastUsedFrame) {
            this.lastUsedFrame = lastUsedFrame;
        }
    }
}
