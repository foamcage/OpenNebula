package zip.nebula.client.ui.image;

import androidx.compose.ui.unit.IntRect;

public interface AnimatedImageDecoder extends AutoCloseable {
   int getHeight();

   int decodeNextFrame(int[] idxs);

   IntRect getFrameBounds(int idx);

   int getLoopCount();

   @Override
   default void close() {
   }

   int getFrameCount();

   int getWidth();
}
