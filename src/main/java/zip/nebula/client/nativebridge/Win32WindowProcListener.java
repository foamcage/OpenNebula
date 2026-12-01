package zip.nebula.client.nativebridge;

import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.LPARAM;
import com.sun.jna.platform.win32.WinDef.LRESULT;
import com.sun.jna.platform.win32.WinDef.WPARAM;
import com.sun.jna.win32.StdCallLibrary.StdCallCallback;

@KeepNative
public interface Win32WindowProcListener extends StdCallCallback {
   @KeepNative
   LRESULT callback(HWND hwnd, int idx, WPARAM wparam, LPARAM lparam);
}
