package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.unit.IntRect;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;

public final class GifCapeAnimation implements AutoCloseable {
   public static final GifCapeAnimation.Companion COMPANION = new GifCapeAnimation.Companion(null);
   public final AnimatedImageDecoder clientInterface;
   public final int[] countArray;
   public NativeImage nativeImage;
   public final NativeImage primaryNativeImage;
   public final int count;
   public final AtomicBoolean activeFlag;
   public final boolean enabled;
   public boolean primaryEnabled;
   public int primaryCount;

   public GifCapeAnimation(AnimatedImageDecoder clientInterface2, int[] countArray2, NativeImage nativeImage2, NativeImage primaryNativeImage2, int count2) {
      this.clientInterface = clientInterface2;
      this.countArray = countArray2;
      this.nativeImage = nativeImage2;
      this.primaryNativeImage = primaryNativeImage2;
      this.count = count2;
      this.activeFlag = new AtomicBoolean(false);
      this.enabled = this.clientInterface.getFrameCount() > 1;
   }

   public final int getCount() {
      return this.count;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final NativeImage getNativeImage() {
      if (this.nativeImage == null) {
         String str = "Required value was null.";
         throw new IllegalStateException(str.toString());
      } else {
         NativeImage nativeImage2 = this.nativeImage;
         this.nativeImage = null;
         return nativeImage2;
      }
   }

   public final synchronized DecodedCapeFrame getGIFCape() {
      if (this.activeFlag.get()) {
         String str = "GIF cape animation is closed";
         throw new IllegalStateException(str.toString());
      } else if (this.primaryNativeImage == null) {
         String text = "Cape animation has no next frame";
         throw new IllegalStateException(text.toString());
      } else {
         NativeImage primaryNativeImage2 = this.primaryNativeImage;
         int idx = this.clientInterface.decodeNextFrame(this.countArray);
         this.primaryCount = (this.primaryCount + 1) % this.clientInterface.getFrameCount();
         IntRect intRect = this.primaryEnabled ? this.clientInterface.getFrameBounds(this.primaryCount) : new IntRect(0, 0, this.clientInterface.getWidth(), this.clientInterface.getHeight());
         GifCapeAnimation.Companion.processTarget(COMPANION, this.countArray, this.clientInterface.getWidth(), intRect, primaryNativeImage2);
         this.primaryEnabled = true;
         return new DecodedCapeFrame(primaryNativeImage2, idx);
      }
   }

   @Override
   public synchronized void close() {
      if (this.activeFlag.compareAndSet(false, true)) {
         if (this.primaryNativeImage != null) {
            this.primaryNativeImage.close();
         }

         if (this.nativeImage != null) {
            this.nativeImage.close();
         }

         this.clientInterface.close();
      }
   }

   public GifCapeAnimation(AnimatedImageDecoder animatedImageDecoder, int[] idxs, NativeImage nativeImage2, NativeImage nativeImage3, int idx, DefaultConstructorMarker defaultMarker) {
      this(animatedImageDecoder, idxs, nativeImage2, nativeImage3, idx);
   }

   public static final class Companion {
      public Companion() {
      }

      public final GifCapeAnimation resolveGIFCapeAnimationIsClosed(byte[] byteVals) {
         AnimatedImageDecoder animatedImageDecoder = ImageDecoderRegistry.INSTANCE.resolveImageData(byteVals);
         NativeImage nativeImage2 = null;

         try {
            int[] idxs = new int[animatedImageDecoder.getWidth() * animatedImageDecoder.getHeight()];
            int idx = animatedImageDecoder.decodeNextFrame(idxs);
            nativeImage2 = new NativeImage(animatedImageDecoder.getWidth(), animatedImageDecoder.getHeight(), false);
            this.processInt(idxs, animatedImageDecoder.getWidth(), new IntRect(0, 0, animatedImageDecoder.getWidth(), animatedImageDecoder.getHeight()), nativeImage2);
            NativeImage nativeImage3 = animatedImageDecoder.getFrameCount() > 1 ? new NativeImage(animatedImageDecoder.getWidth(), animatedImageDecoder.getHeight(), false) : null;
            return new GifCapeAnimation(animatedImageDecoder, idxs, nativeImage2, nativeImage3, idx, null);
         } catch (Throwable throwable) {
            if (nativeImage2 != null) {
               nativeImage2.close();
            }

            animatedImageDecoder.close();
            throw throwable;
         }
      }

      private void processInt(int[] idxs, int idx, IntRect intRect, NativeImage nativeImage2) {
         int top = intRect.getTop();

         for (int i = intRect.getBottom(); top < i; top++) {
            int index = top * idx + intRect.getLeft();
            long val = nativeImage2.getPointer() + (long)index * 4L;
            int index2 = index;

            for (int j = index + intRect.getWidth(); index2 < j; index2++) {
               int index3 = idxs[index2];
               MemoryUtil.memPutInt(val, index3 & -16711936 | index3 >> 16 & 0xFF | (index3 & 0xFF) << 16);
               val += (long)4;
            }
         }
      }

      public static final void processTarget(GifCapeAnimation.Companion companion, int[] idxs, int idx, IntRect intRect, NativeImage nativeImage2) {
         companion.processInt(idxs, idx, intRect, nativeImage2);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
