package zip.nebula.client.ui.image;

import androidx.compose.ui.unit.IntRect;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import kotlin.Triple;
import kotlin.jdk7.AutoCloseableKt;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public final class ImageDecoderRegistry {
   public static final ImageDecoderRegistry INSTANCE = new ImageDecoderRegistry();

   public final int resolveCount(int idx) {
      return idx <= 10 ? 100 : idx;
   }

   public final AnimatedImageDecoder resolveImageData(byte[] byteVals) {
      if (byteVals.length == 0) {
         String str = "Image data is empty";
         throw new IllegalArgumentException(str.toString());
      } else {
         AnimatedImageDecoder animatedImageDecoder = GifImageDecoder.COMPANION.isByte(byteVals)
            ? new GifImageDecoder(byteVals)
            : (WebpAnimationDecoder.COMPANION.isRiff(byteVals) ? new WebpAnimationDecoder(byteVals) : ImageDecoderRegistry.ImageDecodeGuard.INSTANCE.resolveContextForCodeArray(byteVals));
         if (animatedImageDecoder.getWidth() <= 0 || animatedImageDecoder.getHeight() <= 0) {
            String text = "Image dimensions must be positive";
            throw new IllegalArgumentException(text.toString());
         } else if ((long)animatedImageDecoder.getWidth() * (long)animatedImageDecoder.getHeight() > 134217728L) {
            String text2 = "A decoded image frame requires more than 512 MB";
            throw new IllegalArgumentException(text2.toString());
         } else {
            return animatedImageDecoder;
         }
      }
   }

   public final Triple resolveTriple(byte[] byteVals) {
      AutoCloseable autoCloseable = this.resolveImageData(byteVals);
      Throwable ex = null;

      Triple triple;
      try {
         AnimatedImageDecoder animatedImageDecoder = (AnimatedImageDecoder)autoCloseable;
         int[] idxs = new int[animatedImageDecoder.getWidth() * animatedImageDecoder.getHeight()];
         animatedImageDecoder.decodeNextFrame(idxs);
         triple = new Triple(animatedImageDecoder.getWidth(), animatedImageDecoder.getHeight(), idxs);
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         AutoCloseableKt.closeFinally(autoCloseable, ex);
      }

      return triple;
   }

   public final static class ImageDecodeGuard {

       public static final ImageDecoderRegistry.ImageDecodeGuard INSTANCE = new ImageDecoderRegistry.ImageDecodeGuard();

       public final StaticImageDecoder resolveContextForCodeArray(byte[] byteVals) {
           String str = null;
           ByteBuffer byteBuffer = MemoryUtil.memAlloc(byteVals.length);
           StaticImageDecoder staticImageDecoder;
           try {
               byteBuffer.put(byteVals).flip();
               AutoCloseable autoCloseable = MemoryStack.stackPush();
               Throwable ex = null;
               StaticImageDecoder staticImageDecoder2;
               try {
                   MemoryStack memoryStack = (MemoryStack) autoCloseable;
                   IntBuffer intBuffer = memoryStack.mallocInt(1);
                   IntBuffer intBuffer2 = memoryStack.mallocInt(1);
                   IntBuffer intBuffer3 = memoryStack.mallocInt(1);
                   ByteBuffer byteBuffer2 = STBImage.stbi_load_from_memory(byteBuffer, intBuffer, intBuffer2, intBuffer3, 4);
                   if (byteBuffer2 == null) {
                       label143: {
                           String text = STBImage.stbi_failure_reason();
                           if (text != null) {
                               String text2 = text;
                               str = "Unsupported or corrupted image (" + text2 + ")";
                               if ("Unsupported or corrupted image (" + text2 + ")" != null) {
                                   break label143;
                               }
                           }
                           str = "Unsupported or corrupted image";
                       }
                       String text3 = str;
                       throw new IllegalStateException(text3.toString());
                   }
                   ByteBuffer byteBuffer3 = byteBuffer2;
                   StaticImageDecoder staticImageDecoder3;
                   try {
                       int idx = intBuffer.get(0);
                       int index = intBuffer2.get(0);
                       int[] idxs = new int[idx * index];
                       byteBuffer3.order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(idxs);
                       int index2 = 0;
                       for (int i = idxs.length; index2 < i; index2++) {
                           int index3 = idxs[index2];
                           idxs[index2] = index3 & -16711936 | index3 >> 16 & 0xFF | (index3 & 0xFF) << 16;
                       }
                       staticImageDecoder3 = new StaticImageDecoder(idx, index, idxs);
                   } finally {
                       STBImage.stbi_image_free(byteBuffer3);
                   }
                   staticImageDecoder2 = staticImageDecoder3;
               } catch (Throwable throwable) {
                   ex = throwable;
                   throw throwable;
               } finally {
                   AutoCloseableKt.closeFinally(autoCloseable, ex);
               }
               staticImageDecoder = staticImageDecoder2;
           } finally {
               MemoryUtil.memFree(byteBuffer);
           }
           return staticImageDecoder;
       }
   }

    public static final class StaticImageDecoder implements AnimatedImageDecoder {
       public final int width;
       public final int height;
       public final int[] pixels;
       public final int frameCount;
       public final int loopCount;

       @Override
       public int getHeight() {
          return this.height;
       }

       @Override
       public int decodeNextFrame(int[] idxs) {
          KotlinReflectBridge.ArraysKt_copyInto$default(this.pixels, idxs, 0, 0, 0, 14, null);
          return 0;
       }

       @Override
       public IntRect getFrameBounds(int idx) {
          return new IntRect(0, 0, this.getWidth(), this.getHeight());
       }

       @Override
       public int getLoopCount() {
          return this.loopCount;
       }

       public StaticImageDecoder(int width2, int height2, int[] pixels2) {
          this.width = width2;
          this.height = height2;
          this.pixels = pixels2;
          this.frameCount = 1;
          this.loopCount = 1;
       }

       @Override
       public int getFrameCount() {
          return this.frameCount;
       }

       @Override
       public int getWidth() {
          return this.width;
       }
    }
}
