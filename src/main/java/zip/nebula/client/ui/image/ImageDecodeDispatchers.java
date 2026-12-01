package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.Dispatchers;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ImageDecodeDispatchers {
   public static final ImageDecodeDispatchers INSTANCE = new ImageDecodeDispatchers();
   public static final CoroutineDispatcher dispatcher = KotlinReflectBridge.CoroutineDispatcher_limitedParallelism$default(
      Dispatchers.getDefault(), 1, null, 2, null
   );
   public static final CoroutineDispatcher dispatcherPrimary = KotlinReflectBridge.CoroutineDispatcher_limitedParallelism$default(
      Dispatchers.getDefault(), 2, null, 2, null
   );

   public final CoroutineDispatcher getDispatcher() {
      return dispatcher;
   }

   public final CoroutineDispatcher getDispatcherPrimary() {
      return dispatcherPrimary;
   }
}
