package zip.nebula.client.nativebridge;

import androidx.compose.runtime.internal.StabilityInferred;
import com.sun.jna.CallbackReference;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.LPARAM;
import com.sun.jna.platform.win32.WinDef.LRESULT;
import com.sun.jna.platform.win32.WinDef.RECT;
import com.sun.jna.platform.win32.WinDef.WPARAM;
import com.sun.jna.platform.win32.WinUser.HMONITOR;
import com.sun.jna.platform.win32.WinUser.MONITORINFO;
import com.sun.jna.platform.win32.WinUser.WINDOWPLACEMENT;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWNativeWin32;
import zip.nebula.client.util.player.MinecraftAccessor;

@StabilityInferred(
   parameters = 1
)
public final class Win32WindowController {
   public static final Win32WindowController INSTANCE = new Win32WindowController();
   public static long glfwWindow;
   public static HWND hwnd;
   public static Pointer originalWndProc;
   public static volatile boolean stripClientFrame;
   public static volatile boolean miniWindowMode;
   public static volatile boolean allowResize;
   public static volatile Win32WindowController.Rect overrideMaxRect;

   public final void attachWindow(long longVal) {
      if (originalWndProc == null) {
         glfwWindow = longVal;
         hwnd = new HWND(Pointer.createConstant(GLFWNativeWin32.glfwGetWin32Window(longVal)));
         HWND hwnd2 = hwnd;
         if (hwnd == null) {
            hwnd2 = null;
         }

         originalWndProc = User32.INSTANCE.GetWindowLongPtr(hwnd2, -4).toPointer();
         hwnd2 = hwnd;
         if (hwnd == null) {
            hwnd2 = null;
         }

         User32.INSTANCE.SetWindowLongPtr(hwnd2, -4, CallbackReference.getFunctionPointer(Win32WindowController.WindowProcCallback.INSTANCE));
      }
   }

   public final Win32WindowController.Rect getWindowRect() {
      int[] idxs = new int[1];
      int[] idxs2 = new int[1];
      int[] idxs3 = new int[1];
      int[] idxs4 = new int[1];
      GLFW.glfwGetWindowPos(glfwWindow, idxs, idxs2);
      GLFW.glfwGetWindowSize(glfwWindow, idxs3, idxs4);
      return new Win32WindowController.Rect(idxs[0], idxs2[0], idxs[0] + idxs3[0], idxs2[0] + idxs4[0]);
   }

   public final WINDOWPLACEMENT enterBorderlessFullscreen() {
      boolean isMaximized = this.isMaximized();
      WINDOWPLACEMENT windowplacement = this.queryWindowPlacement();
      windowplacement.showCmd = isMaximized ? 3 : 1;
      Win32WindowController.Rect currentMonitorRect = this.getCurrentMonitorRect();
      stripClientFrame = true;
      if (isMaximized) {
         this.applyWindowPlacement(1, this.toWorkspaceCoordinates(currentMonitorRect));
      }

      this.setWindowBounds(currentMonitorRect);
      return windowplacement;
   }

   public final void exitBorderlessFullscreen(WINDOWPLACEMENT windowplacement) {
      stripClientFrame = false;
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      User32.INSTANCE.SetWindowPlacement(hwnd2, windowplacement);
      this.refreshWindowFrame();
   }

   public final Win32WindowController.SavedWindowState enterMiniWindow(Win32WindowController.Rect rect, boolean flag) {
      Win32WindowController.SavedWindowState savedWindowState = new Win32WindowController.SavedWindowState(
         this.getWindowRect(), !stripClientFrame, this.isMaximized(), this.fromWin32Rect(this.queryWindowPlacement().rcNormalPosition)
      );
      allowResize = flag;
      if (savedWindowState.isWasDecorated()) {
         stripClientFrame = true;
         if (savedWindowState.isWasMaximized()) {
            this.refreshWindowFrame();
         } else {
            this.setWindowBounds(savedWindowState.getWindowRect());
            this.maximizeWithOverrideRect(savedWindowState.getWindowRect());
         }
      } else {
         Win32WindowController.Rect rect2 = Win32WindowController.Rect.copyWithDefaults(
            savedWindowState.getWindowRect(), 0, 0, savedWindowState.getWindowRect().getRight() - 1, savedWindowState.getWindowRect().getBottom() - 1, 3, null
         );
         this.setWindowBounds(rect2);
         this.maximizeWithOverrideRect(rect2);
      }

      this.setMaximizedNormalPosition(this.toWorkspaceCoordinates(rect));
      miniWindowMode = true;
      this.restoreWindowShow();
      return savedWindowState;
   }

   public final void exitMiniWindow(Win32WindowController.SavedWindowState savedWindowState) {
      miniWindowMode = false;
      if (savedWindowState.isWasMaximized()) {
         stripClientFrame = false;
         this.refreshWindowFrame();
         HWND hwnd2 = hwnd;
         if (hwnd == null) {
            hwnd2 = null;
         }

         User32.INSTANCE.ShowWindow(hwnd2, 3);
         this.setMaximizedNormalPosition(savedWindowState.getNormalPlacementRect());
      } else {
         this.maximizeWithOverrideRect(this.getWindowRect());
         if (savedWindowState.isWasDecorated()) {
            stripClientFrame = false;
            this.refreshWindowFrame();
         }

         Win32WindowController.Rect rect = savedWindowState.isWasDecorated() ? this.expandClientRectForDpi(savedWindowState.getWindowRect()) : savedWindowState.getWindowRect();
         this.setMaximizedNormalPosition(this.toWorkspaceCoordinates(rect));
         this.restoreWindowShow();
      }
   }

   private final void maximizeWithOverrideRect(Win32WindowController.Rect rect) {
      overrideMaxRect = rect;
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      User32.INSTANCE.ShowWindow(hwnd2, 3);
   }

   private final void restoreWindowShow() {
      overrideMaxRect = null;
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      User32.INSTANCE.ShowWindow(hwnd2, 9);
   }

   private final void setMaximizedNormalPosition(Win32WindowController.Rect rect) {
      this.applyWindowPlacement(3, rect);
   }

   private final void applyWindowPlacement(int idx, Win32WindowController.Rect rect) {
      WINDOWPLACEMENT windowplacement = this.queryWindowPlacement();
      windowplacement.showCmd = idx;
      windowplacement.rcNormalPosition = this.toWin32Rect(rect);
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      User32.INSTANCE.SetWindowPlacement(hwnd2, windowplacement);
   }

   private final WINDOWPLACEMENT queryWindowPlacement() {
      WINDOWPLACEMENT windowplacement = new WINDOWPLACEMENT();
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      User32.INSTANCE.GetWindowPlacement(hwnd2, windowplacement);
      return windowplacement;
   }

   private final boolean isMaximized() {
      return GLFW.glfwGetWindowAttrib(glfwWindow, 131080) == 1;
   }

   private final void setWindowBounds(Win32WindowController.Rect rect) {
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      User32.INSTANCE.SetWindowPos(hwnd2, null, rect.getLeft(), rect.getTop(), rect.getWidth(), rect.getHeight(), 52);
   }

   private final void refreshWindowFrame() {
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      User32.INSTANCE.SetWindowPos(hwnd2, null, 0, 0, 0, 0, 55);
   }

   private final Win32WindowController.Rect expandClientRectForDpi(Win32WindowController.Rect rect) {
      RECT rect2 = this.toWin32Rect(rect);
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      int idx = User32.INSTANCE.GetWindowLongPtr(hwnd2, -16).intValue();
      hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      int index = User32.INSTANCE.GetWindowLongPtr(hwnd2, -20).intValue();
      WinUser32Dpi native_instance = WinUser32Dpi.Companion.getNATIVE_INSTANCE();
      WinUser32Dpi native_instance2 = WinUser32Dpi.Companion.getNATIVE_INSTANCE();
      HWND hwnd3 = hwnd;
      if (hwnd == null) {
         hwnd3 = null;
      }

      native_instance.AdjustWindowRectExForDpi(rect2, idx, false, index, native_instance2.GetDpiForWindow(hwnd3));
      return this.fromWin32Rect(rect2);
   }

   private final Win32WindowController.Rect getCurrentMonitorRect() {
      HWND hwnd2 = hwnd;
      if (hwnd == null) {
         hwnd2 = null;
      }

      return this.fromWin32Rect(this.queryMonitorInfo(User32.INSTANCE.MonitorFromWindow(hwnd2, 2)).rcMonitor);
   }

   private final MONITORINFO queryMonitorInfo(HMONITOR hmonitor) {
      MONITORINFO monitorinfo = new MONITORINFO();
      User32.INSTANCE.GetMonitorInfo(hmonitor, monitorinfo);
      return monitorinfo;
   }

   private final Win32WindowController.Rect toWorkspaceCoordinates(Win32WindowController.Rect rect) {
      MONITORINFO monitorinfo = this.queryMonitorInfo(User32.INSTANCE.MonitorFromRect(this.toWin32Rect(rect), 2));
      int idx = monitorinfo.rcWork.left - monitorinfo.rcMonitor.left;
      int index = monitorinfo.rcWork.top - monitorinfo.rcMonitor.top;
      return new Win32WindowController.Rect(rect.getLeft() - idx, rect.getTop() - index, rect.getRight() - idx, rect.getBottom() - index);
   }

   private final Win32WindowController.Rect fromWin32Rect(RECT rect) {
      return new Win32WindowController.Rect(rect.left, rect.top, rect.right, rect.bottom);
   }

   private final RECT toWin32Rect(Win32WindowController.Rect rect) {
      RECT rect2 = new RECT();
      rect2.left = rect.getLeft();
      rect2.top = rect.getTop();
      rect2.right = rect.getRight();
      rect2.bottom = rect.getBottom();
      return rect2;
   }

   private final LRESULT handleNcCalcSize(HWND hwnd2, WPARAM wparam, LPARAM lparam) {
      if (overrideMaxRect == null && this.isMaximized()) {
         Pointer pointer = new Pointer(lparam.longValue());
         int intVal = pointer.getInt(0L);
         int intVal2 = pointer.getInt(4L);
         User32.INSTANCE.CallWindowProc(originalWndProc, hwnd2, 131, wparam, lparam);
         pointer.setInt(4L, intVal2 + pointer.getInt(0L) - intVal);
      }

      return new LRESULT(0L);
   }

   private final LRESULT handleGetMinMaxInfo(Win32WindowController.Rect rect, HWND hwnd2, WPARAM wparam, LPARAM lparam) {
      LRESULT lresult = User32.INSTANCE.CallWindowProc(originalWndProc, hwnd2, 36, wparam, lparam);
      RECT rcMonitor = this.queryMonitorInfo(User32.INSTANCE.MonitorFromWindow(hwnd2, 2)).rcMonitor;
      Pointer pointer = new Pointer(lparam.longValue());
      pointer.setInt(8L, rect.getWidth());
      pointer.setInt(12L, rect.getHeight());
      pointer.setInt(16L, rect.getLeft() - rcMonitor.left);
      pointer.setInt(20L, rect.getTop() - rcMonitor.top);
      pointer.setInt(32L, Math.max(pointer.getInt(32L), rect.getWidth()));
      pointer.setInt(36L, Math.max(pointer.getInt(36L), rect.getHeight()));
      return lresult;
   }

   private final LRESULT handleNcHitTest(HWND hwnd2, LPARAM lparam) {
      if (!allowResize) {
         return new LRESULT(2L);
      } else {
         RECT rect = new RECT();
         User32.INSTANCE.GetWindowRect(hwnd2, rect);
         short shortVal = (short)((int)lparam.longValue());
         short shortVal2 = (short)((int)(lparam.longValue() >> 16));
         int resizeBorderWidth = this.getResizeBorderWidth(hwnd2);
         boolean flag = shortVal < rect.left + resizeBorderWidth;
         boolean flag2 = shortVal >= rect.right - resizeBorderWidth;
         boolean flag3 = shortVal2 < rect.top + resizeBorderWidth;
         boolean flag4 = shortVal2 >= rect.bottom - resizeBorderWidth;
         int idx = flag3 && flag
            ? 13
            : (flag3 && flag2 ? 14 : (flag4 && flag ? 16 : (flag4 && flag2 ? 17 : (flag ? 10 : (flag2 ? 11 : (flag3 ? 12 : (flag4 ? 15 : 2)))))));
         return new LRESULT((long)idx);
      }
   }

   private final int getResizeBorderWidth(HWND hwnd2) {
      RECT rect = new RECT();
      WinUser32Dpi.Companion.getNATIVE_INSTANCE().AdjustWindowRectExForDpi(rect, -2147221504, false, 0, WinUser32Dpi.Companion.getNATIVE_INSTANCE().GetDpiForWindow(hwnd2));
      return -rect.left;
   }

   public static final boolean isStripClientFrame() {
      return stripClientFrame;
   }

   public static final LRESULT accessHandleNcCalcSize(Win32WindowController win32WindowController, HWND hwnd2, WPARAM wparam, LPARAM lparam) {
      return win32WindowController.handleNcCalcSize(hwnd2, wparam, lparam);
   }

   public static final Win32WindowController.Rect getOverrideMaxRect() {
      return overrideMaxRect;
   }

   public static final LRESULT accessHandleGetMinMaxInfo(Win32WindowController win32WindowController, Win32WindowController.Rect rect, HWND hwnd2, WPARAM wparam, LPARAM lparam) {
      return win32WindowController.handleGetMinMaxInfo(rect, hwnd2, wparam, lparam);
   }

   public static final boolean isMiniWindowMode() {
      return miniWindowMode;
   }

   public static final LRESULT accessHandleNcHitTest(Win32WindowController win32WindowController, HWND hwnd2, LPARAM lparam) {
      return win32WindowController.handleNcHitTest(hwnd2, lparam);
   }

   public static final Pointer getOriginalWndProc() {
      return originalWndProc;
   }

   @StabilityInferred(
      parameters = 1
   )
   public static final class SavedWindowState {
      public final Win32WindowController.Rect windowRect;
      public final boolean wasDecorated;
      public final boolean wasMaximized;
      public final Win32WindowController.Rect normalPlacementRect;

      public SavedWindowState(Win32WindowController.Rect windowRect2, boolean wasDecorated2, boolean wasMaximized2, Win32WindowController.Rect normalPlacementRect2) {
         this.windowRect = windowRect2;
         this.wasDecorated = wasDecorated2;
         this.wasMaximized = wasMaximized2;
         this.normalPlacementRect = normalPlacementRect2;
      }

      public final Win32WindowController.Rect getWindowRect() {
         return this.windowRect;
      }

      public final boolean isWasDecorated() {
         return this.wasDecorated;
      }

      public final boolean isWasMaximized() {
         return this.wasMaximized;
      }

      public final Win32WindowController.Rect getNormalPlacementRect() {
         return this.normalPlacementRect;
      }
   }

   @StabilityInferred(
      parameters = 1
   )
   public static final class Rect {
      public final int left;
      public final int top;
      public final int right;
      public final int bottom;
      public final int width;
      public final int height;

      public Rect(int left2, int top2, int right2, int bottom2) {
         this.left = left2;
         this.top = top2;
         this.right = right2;
         this.bottom = bottom2;
         this.width = this.right - this.left;
         this.height = this.bottom - this.top;
      }

      public final int getLeft() {
         return this.left;
      }

      public final int getTop() {
         return this.top;
      }

      public final int getRight() {
         return this.right;
      }

      public final int getBottom() {
         return this.bottom;
      }

      public final int getWidth() {
         return this.width;
      }

      public final int getHeight() {
         return this.height;
      }

      public final Win32WindowController.Rect copy(int idx, int index, int offset, int step) {
         return new Win32WindowController.Rect(idx, index, offset, step);
      }

      public static Win32WindowController.Rect copyWithDefaults(Win32WindowController.Rect rect, int idx, int index, int offset, int step, int cursor, Object obj) {
         if ((cursor & 1) != 0) {
            idx = rect.left;
         }

         if ((cursor & 2) != 0) {
            index = rect.top;
         }

         if ((cursor & 4) != 0) {
            offset = rect.right;
         }

         if ((cursor & 8) != 0) {
            step = rect.bottom;
         }

         return rect.copy(idx, index, offset, step);
      }

      @Override
      public String toString() {
         int bottom2 = this.bottom;
         int right2 = this.right;
         int top2 = this.top;
         int left2 = this.left;
         return "Rect(left=" + left2 + ", top=" + top2 + ", right=" + right2 + ", bottom=" + bottom2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.left);
         idx = idx * 31 + Integer.hashCode(this.top);
         idx = idx * 31 + Integer.hashCode(this.right);
         return idx * 31 + Integer.hashCode(this.bottom);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof Win32WindowController.Rect)) {
            return false;
         } else {
            Win32WindowController.Rect rect = (Win32WindowController.Rect)other;
            if (this.left != rect.left) {
               return false;
            } else if (this.top != rect.top) {
               return false;
            } else {
               return !(this.right != rect.right) && (this.bottom == rect.bottom);
            }
         }
      }
   }

   public static final class WindowProcCallback implements Win32WindowProcListener {
      public static final Win32WindowController.WindowProcCallback INSTANCE = new Win32WindowController.WindowProcCallback();

      @Override
      public LRESULT callback(HWND hwnd2, int idx, WPARAM wparam, LPARAM lparam) {
         switch (idx) {
            case 36:
               Win32WindowController.Rect overrideMaxRect2 = Win32WindowController.getOverrideMaxRect();
               if (overrideMaxRect2 != null) {
                  return Win32WindowController.accessHandleGetMinMaxInfo(Win32WindowController.INSTANCE, overrideMaxRect2, hwnd2, wparam, lparam);
               }
               break;
            case 131:
               if (Win32WindowController.isStripClientFrame() && wparam.longValue() != 0L) {
                  return Win32WindowController.accessHandleNcCalcSize(Win32WindowController.INSTANCE, hwnd2, wparam, lparam);
               }
               break;
            case 132:
               if (Win32WindowController.isMiniWindowMode()) {
                  return Win32WindowController.accessHandleNcHitTest(Win32WindowController.INSTANCE, hwnd2, lparam);
               }
               break;
            case 274:
               if (Win32WindowController.isMiniWindowMode() && (wparam.intValue() & 65520) == 61488) {
                  return new LRESULT(0L);
               }
         }

         return User32.INSTANCE.CallWindowProc(Win32WindowController.getOriginalWndProc(), hwnd2, idx, wparam, lparam);
      }
   }
}
