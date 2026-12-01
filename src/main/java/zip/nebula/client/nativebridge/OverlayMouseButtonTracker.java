package zip.nebula.client.nativebridge;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmStatic;
import zip.nebula.client.ui.screen.MacOsWindowInterop;

@StabilityInferred(
   parameters = 1
)
public final class OverlayMouseButtonTracker {
   public static final OverlayMouseButtonTracker INSTANCE = new OverlayMouseButtonTracker();
   public static volatile long trackedWindowHandle;
   public static int pressedButtonMask;

   public final void setTrackedWindowHandle(long longVal) {
      trackedWindowHandle = longVal;
   }

   @JvmStatic
   public static final boolean onMouseButtonEvent(long longVal, int idx, int index) {
      if (!(0 <= idx) || (idx >= 32)) {
         return false;
      } else {
         int flags = 1 << idx;
         if (index == 0) {
            if ((pressedButtonMask & flags) == 0) {
               return false;
            } else {
               pressedButtonMask &= ~flags;
               return true;
            }
         } else if (trackedWindowHandle != 0L && longVal == trackedWindowHandle) {
            pressedButtonMask |= flags;
            if (idx == 0) {
               MacOsWindowInterop.INSTANCE.canHandleTimestamp(MacOsWindowInterop.INSTANCE.transformTimestamp(longVal));
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public final void reset() {
      trackedWindowHandle = 0L;
      pressedButtonMask = 0;
   }
}
