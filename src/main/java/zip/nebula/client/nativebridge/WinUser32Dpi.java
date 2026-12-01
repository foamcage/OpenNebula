package zip.nebula.client.nativebridge;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.RECT;
import com.sun.jna.win32.StdCallLibrary;

@KeepNative
public interface WinUser32Dpi extends StdCallLibrary {
   WinUser32Dpi.User Companion = WinUser32Dpi.User.INSTANCE;

   boolean AdjustWindowRectExForDpi(RECT rect, int idx, boolean flag, int index, int offset);

   int GetDpiForWindow(HWND hwnd);

   public static final class User {
      public static final WinUser32Dpi.User INSTANCE = new WinUser32Dpi.User();
      public static final WinUser32Dpi NATIVE_INSTANCE = (WinUser32Dpi)Native.load("user32", WinUser32Dpi.class);

      public final WinUser32Dpi getNATIVE_INSTANCE() {
         return NATIVE_INSTANCE;
      }
   }
}
