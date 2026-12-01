package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.unit.IntRect;
import java.nio.ByteBuffer;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;

public final class AnimatedImageAsset {
   public static final AnimatedImageAsset.Companion COMPANION = new AnimatedImageAsset.Companion(null);
   public final byte[] rawBytes;
   public final int width;
   public final int height;
   public final int frameCount;
   public final int loopCount;
   public final int firstFrameDelayMs;
   public final int[] initialPixels;
   public final IntRect[] frameDirtyRects;
   public final boolean animated;
   public final NebulaComposeImage image;
   public final int prefetchWindow;
   public ByteBuffer[] cachedFrameBuffers;
   public final int[] frameDelaysMs;
   @JvmField
   public static final int STABILITY_FLAGS = 8;

   public AnimatedImageAsset(byte[] byteVals, int idx, int offset, int step, int cursor, int count, int[] idxs, IntRect[] intRects) {
      AnimatedImageAsset animatedImageAsset;
      ByteBuffer[] byteBuffers;
      label30: {
         /* implicit super(); */
         this.rawBytes = byteVals;
         this.width = idx;
         this.height = offset;
         this.frameCount = step;
         this.loopCount = cursor;
         this.firstFrameDelayMs = count;
         this.initialPixels = idxs;
         this.frameDirtyRects = intRects;
         this.animated = this.frameCount > 1;
         NebulaComposeImage nebulaComposeImage = new NebulaComposeImage(this.width, this.height);
         nebulaComposeImage.setCountArray(this.initialPixels);
         this.image = nebulaComposeImage;
         this.prefetchWindow = (int)RangesKt.coerceIn(67108864L / ((long)this.width * (long)this.height * (long)4), 1L, 3L);
         animatedImageAsset = this;
         if (this.animated) {
            IntRect[] frameDirtyRects2 = this.frameDirtyRects;
            long val = 0L;
            int index = 0;

            for (int i = frameDirtyRects2.length; index < i; index++) {
               IntRect intRect = frameDirtyRects2[index];
               long val2 = (long)intRect.getWidth() * (long)intRect.getHeight() * (long)4;
               val += val2;
            }

            animatedImageAsset = this;
            if (val <= 67108864L) {
               byteBuffers = new ByteBuffer[this.frameCount];
               break label30;
            }
         }

         byteBuffers = null;
      }

      animatedImageAsset.cachedFrameBuffers = byteBuffers;
      int[] idxs2 = new int[this.frameCount];
      idxs2[0] = this.firstFrameDelayMs;
      this.frameDelaysMs = idxs2;
      if (this.cachedFrameBuffers != null) {
         this.cachedFrameBuffers[0] = this.packDirtyRectPixels(this.initialPixels, 0);
      }
   }

   public final int getWidth() {
      return this.width;
   }

   public final int getHeight() {
      return this.height;
   }

   public final int getFrameCount() {
      return this.frameCount;
   }

   public final int getLoopCount() {
      return this.loopCount;
   }

   public final int getFirstFrameDelayMs() {
      return this.firstFrameDelayMs;
   }

   public final int[] getInitialPixels() {
      return this.initialPixels;
   }

   public final boolean isAnimated() {
      return this.animated;
   }

   public final NebulaComposeImage getImage() {
      return this.image;
   }

   public final int getPrefetchWindow() {
      return this.prefetchWindow;
   }

   public final AnimatedImageDecoder openDecoder() {
      return ImageDecoderRegistry.INSTANCE.resolveImageData(this.rawBytes);
   }

   public final IntRect getDirtyRect(int idx) {
      return this.frameDirtyRects[idx];
   }

   public final synchronized AnimatedImageAsset.CachedFrame getCachedFrame(int idx) {
      if (this.cachedFrameBuffers != null) {
         if (this.cachedFrameBuffers[idx] != null) {
            ByteBuffer byteBuffer = (this.cachedFrameBuffers[idx]);
            return new AnimatedImageAsset.CachedFrame(byteBuffer, this.frameDelaysMs[idx]);
         }
      }

      return null;
   }

   public final synchronized ByteBuffer cacheFramePixels(int idx, int[] idxs, int index) {
      if (this.cachedFrameBuffers == null) {
         return null;
      } else {
         ByteBuffer[] cachedFrameBuffers2 = this.cachedFrameBuffers;
         this.frameDelaysMs[idx] = index;
         ByteBuffer byteBuffer = cachedFrameBuffers2[idx];
         if (cachedFrameBuffers2[idx] == null) {
            ByteBuffer byteBuffer2 = this.packDirtyRectPixels(idxs, idx);
            cachedFrameBuffers2[idx] = byteBuffer2;
            byteBuffer = byteBuffer2;
         }

         return byteBuffer;
      }
   }

   private ByteBuffer packDirtyRectPixels(int[] idxs, int idx) {
      IntRect intRect = this.frameDirtyRects[idx];
      return NebulaComposeImage.COMPANION.resolveBuffer(idxs, this.width, intRect, ByteBuffer.allocateDirect(intRect.getWidth() * intRect.getHeight() * 4));
   }

   public AnimatedImageAsset(byte[] byteVals, int idx, int index, int offset, int step, int cursor, int[] idxs, IntRect[] intRects, DefaultConstructorMarker defaultMarker) {
      this(byteVals, idx, index, offset, step, cursor, idxs, intRects);
   }

   public static final class Companion {
      public Companion() {
      }

      public final AnimatedImageAsset decode(byte[] byteVals) {
         AutoCloseable autoCloseable = ImageDecoderRegistry.INSTANCE.resolveImageData(byteVals);
         Throwable ex = null;

         AnimatedImageAsset animatedImageAsset;
         try {
            AnimatedImageDecoder animatedImageDecoder = (AnimatedImageDecoder)autoCloseable;
            int[] idxs = new int[animatedImageDecoder.getWidth() * animatedImageDecoder.getHeight()];
            int idx = animatedImageDecoder.decodeNextFrame(idxs);
            int index = 0;
            int frameCount2 = animatedImageDecoder.getFrameCount();

            IntRect[] intRects;
            for (intRects = new IntRect[frameCount2]; index < frameCount2; index++) {
               intRects[index] = animatedImageDecoder.getFrameBounds(index);
            }

            animatedImageAsset = new AnimatedImageAsset(byteVals, animatedImageDecoder.getWidth(), animatedImageDecoder.getHeight(), animatedImageDecoder.getFrameCount(), animatedImageDecoder.getLoopCount(), idx, idxs, intRects, null);
         } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
         } finally {
            AutoCloseableKt.closeFinally(autoCloseable, ex);
         }

         return animatedImageAsset;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static final class CachedFrame {
      public final ByteBuffer pixels;
      public final int delayMs;

      public CachedFrame(ByteBuffer pixels2, int delayMs2) {
         this.pixels = pixels2;
         this.delayMs = delayMs2;
      }

      public final ByteBuffer getPixels() {
         return this.pixels;
      }

      public final int getDelayMs() {
         return this.delayMs;
      }
   }
}
