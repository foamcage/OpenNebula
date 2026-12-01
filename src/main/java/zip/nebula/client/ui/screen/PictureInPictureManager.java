package zip.nebula.client.ui.screen;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.BaseTSD.LONG_PTR;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.ptr.IntByReference;
import dev.obliqa.ObliqaBootstrapGuard;
import java.nio.IntBuffer;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.nativebridge.BorderlessFullscreenManager;
import zip.nebula.client.nativebridge.OverlayMouseButtonTracker;
import zip.nebula.client.nativebridge.Win32WindowController;
import zip.nebula.client.nativebridge.WinDwmApi;
import zip.nebula.client.nativebridge.WinNtDll;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;

public final class PictureInPictureManager {
   public static final PictureInPictureManager INSTANCE = new PictureInPictureManager();
   public static volatile boolean active;
   public static PictureInPictureManager.SessionState savedSession;
   public static PictureInPictureManager.Size fallbackSize = new PictureInPictureManager.Size(854, 480);

   private void applyMacOsWindowStyle(long longVal) {
      long val = MacOsWindowInterop.INSTANCE.transformTimestamp(longVal);
      if (val == 0L) {
         NebulaClient.INSTANCE.getLOGGER().error("[PiP] Failed to get NSWindow");
      } else {
         if (ClientGeneralSettings.INSTANCE.getPipWindowScalable()) {
            MacOsWindowInterop.INSTANCE.applyTimestamp(val, MacOsWindowInterop.INSTANCE.resolveStyleMask(val) | 8L);
         }

         if (ClientGeneralSettings.INSTANCE.getPipWindowTransparent()) {
            MacOsWindowInterop.INSTANCE.applyTimestampAlt(val, ClientGeneralSettings.INSTANCE.getPipWindowOpacity().doubleValue() / 255.0);
         }

         OverlayMouseButtonTracker.INSTANCE.setTrackedWindowHandle(longVal);
      }
   }

   public final void enterPip() {
      if (!active) {
         long val = MinecraftAccessor.getInstance().getWindow().handle();
         PictureInPictureManager.Size size = new PictureInPictureManager.Size(
            MinecraftAccessor.getInstance().getWindow().getWidth(), MinecraftAccessor.getInstance().getWindow().getHeight()
         );
         fallbackSize = size;
         boolean flag = MinecraftAccessor.getInstance().getWindow().isFullscreen() && !BorderlessFullscreenManager.INSTANCE.isBorderlessActive();
         if (flag) {
            MinecraftAccessor.getInstance().getWindow().toggleFullScreen();
            MinecraftAccessor.getInstance().getWindow().updateFullscreenIfChanged();
         }

         PictureInPictureManager.Size size2 = new PictureInPictureManager.Size(ClientGeneralSettings.INSTANCE.getPipWindowWidth().intValue(), ClientGeneralSettings.INSTANCE.getPipWindowHeight().intValue());
         PictureInPictureManager.Position position = this.findSavedPipPosition(size2);
         if (position == null) {
            position = this.computeDefaultPipPosition(size2);
            if (position == null) {
               position = this.getCurrentWindowPosition();
            }
         }

         PictureInPictureManager.Position position2 = position;
         Integer index = NebulaRuntime.getIndex();
         byte sizeDp = 1;
         PictureInPictureManager.SavedWindowState savedWindowState = index != null && index == sizeDp ? this.enterWindowsPip(val, position2, size2) : this.enterGlfwPip(val, position2, size2);
         savedSession = new PictureInPictureManager.SessionState(size, flag, savedWindowState);
         active = true;
         MouseUngrabController.INSTANCE.requestUngrab();
         this.syncWindowDimensions();
         MinecraftAccessor.getInstance().framebufferSizeChanged();
      }
   }

   private void applyWindowsWindowStyle() {
      long nativeWindowHandle = PictureInPictureManager.NativeWindowHandleBridge.getNativeWindowHandle();
      if (nativeWindowHandle == 0L) {
         NebulaClient.INSTANCE.getLOGGER().error("[PiP] Failed to get HWND");
      } else {
         HWND hwnd = new HWND(Pointer.createConstant(nativeWindowHandle));
         if (ClientGeneralSettings.INSTANCE.getPipWindowTransparent()) {
            LONG_PTR long_ptr = User32.INSTANCE.GetWindowLongPtr(hwnd, -20);
            long val = long_ptr.longValue() | 524288L;
            User32.INSTANCE.SetWindowLongPtr(hwnd, -20, Pointer.createConstant(val));
            User32.INSTANCE.SetLayeredWindowAttributes(hwnd, 0, (byte)ClientGeneralSettings.INSTANCE.getPipWindowOpacity().intValue(), 2);
         }

         int idx = ((Number)WinNtDll.Companion.getPair().component2()).intValue();
         if (idx >= 22621) {
            WinDwmApi.Companion.getNATIVE_INSTANCE().DwmSetWindowAttribute(hwnd, 20, new IntByReference(1), 4);
            WinDwmApi.Dwmapi.Mode DWMSBT_TRANSIENTWINDOW = WinDwmApi.Dwmapi.Mode.DWMSBT_TRANSIENTWINDOW;
            WinDwmApi.Companion.getNATIVE_INSTANCE().DwmSetWindowAttribute(hwnd, 38, new IntByReference(DWMSBT_TRANSIENTWINDOW.ordinal()), 4);
            WinDwmApi.Dwmapi.PrimaryMode primaryMode = ClientGeneralSettings.INSTANCE.getPipWindowRemoveRoundCorners() ? WinDwmApi.Dwmapi.PrimaryMode.DWMWCP_DONOTROUND : WinDwmApi.Dwmapi.PrimaryMode.DWMWCP_ROUND;
            WinDwmApi.Companion.getNATIVE_INSTANCE().DwmSetWindowAttribute(hwnd, 33, new IntByReference(primaryMode.ordinal()), 4);
         }
      }
   }

   public final void setFallbackSize(int idx, int index) {
      fallbackSize = new PictureInPictureManager.Size(RangesKt.coerceAtLeast(idx, 1), RangesKt.coerceAtLeast(index, 1));
   }

   public final void refreshPipLayout() {
      if (active) {
         this.syncWindowDimensions();
         resizeRenderTargetDefault(this, null, 1, null);
         MinecraftAccessor.getInstance().resizeGui();
      }
   }

   private void restoreGlfwWindow(long longVal, PictureInPictureManager.GlfwWindowState glfwWindowState) {
      if (GLFW.glfwGetWindowAttrib(longVal, 131080) == 1) {
         GLFW.glfwRestoreWindow(longVal);
      }

      Integer index = NebulaRuntime.getIndex();
      byte sizeDp = 2;
      if (index != null && index == sizeDp) {
         ClientBootstrap.processTaskPrimary(((Runnable) () -> PictureInPictureManager.restoreMacOsWindowStyleCallback(longVal)));
      }

      GLFW.glfwSetWindowAttrib(longVal, 131077, 1);
      GLFW.glfwSetWindowAttrib(longVal, 131079, 0);
      GLFW.glfwSetWindowAttrib(longVal, 131075, 1);
      GLFW.glfwSetWindowSize(longVal, glfwWindowState.getSize().getWidth(), glfwWindowState.getSize().getHeight());
      GLFW.glfwSetWindowPos(longVal, glfwWindowState.getPosition().getX(), glfwWindowState.getPosition().getY());
      if (glfwWindowState.isMaximized()) {
         GLFW.glfwMaximizeWindow(longVal);
      }
   }

   private void restoreMacOsWindowStyle(long longVal) {
      OverlayMouseButtonTracker.INSTANCE.reset();
      long val = MacOsWindowInterop.INSTANCE.transformTimestamp(longVal);
      if (val != 0L) {
         MacOsWindowInterop.INSTANCE.applyTimestampAlt(val, 1.0);
      }
   }

   private PictureInPictureManager.Size getCurrentWindowSize() {
      int[] idxs = new int[1];
      int[] idxs2 = new int[1];
      GLFW.glfwGetWindowSize(MinecraftAccessor.getInstance().getWindow().handle(), idxs, idxs2);
      return new PictureInPictureManager.Size(idxs[0], idxs2[0]);
   }

   public final void togglePip() {
      if (active) {
         this.exitPip();
      } else {
         this.enterPip();
      }
   }

   private PictureInPictureManager.SavedWindowState enterWindowsPip(long longVal, PictureInPictureManager.Position position, PictureInPictureManager.Size size) {
      ObjectRef objectRef = new ObjectRef();
      ClientBootstrap.processTaskPrimary(((Runnable) () -> PictureInPictureManager.enterWindowsPipCallback(longVal, position, size, objectRef)));
      return new PictureInPictureManager.WindowsWindowState(objectRef.element == null ? null : (Win32WindowController.SavedWindowState)objectRef.element);
   }

   public final void exitPip() {
      if (active) {
         this.saveCurrentPipBounds();
         active = false;
         long val = MinecraftAccessor.getInstance().getWindow().handle();
         PictureInPictureManager.SessionState sessionState = savedSession;
         PictureInPictureManager.SavedWindowState windowState = sessionState.getWindowState();
         switch ((Object) (windowState)) {
            case zip.nebula.client.ui.screen.PictureInPictureManager.WindowsWindowState _ -> {
      ClientBootstrap.processTaskPrimary(((Runnable) () -> PictureInPictureManager.restoreWindowsPipCallback(val, windowState)));
            }
            case zip.nebula.client.ui.screen.PictureInPictureManager.GlfwWindowState _ -> {
      this.restoreGlfwWindow(val, (PictureInPictureManager.GlfwWindowState)windowState);
            }
            case null, default -> {
      throw new NoWhenBranchMatchedException();
            }
         }

         if (sessionState.isWasFullscreen()) {
            MinecraftAccessor.getInstance().getWindow().toggleFullScreen();
         }

         if (!MacroLifecycleManager.INSTANCE.hasState() && MouseUngrabController.INSTANCE.isMouseUngrabbed()) {
            MouseUngrabController.INSTANCE.requestRegrab();
         }

         MinecraftAccessor.getInstance().getWindow().setWidth(sessionState.getOriginalFramebufferSize().getWidth());
         MinecraftAccessor.getInstance().getWindow().setHeight(sessionState.getOriginalFramebufferSize().getHeight());
         MinecraftAccessor.getInstance().framebufferSizeChanged();
         savedSession = null;
      }
   }

   public final boolean isActive() {
      return active;
   }

   public final void syncWindowDimensions() {
      if (active) {
         PictureInPictureManager.Size size = this.computeRenderSize();
         if (MinecraftAccessor.getInstance().getWindow().getWidth() != size.getWidth()) {
            MinecraftAccessor.getInstance().getWindow().setWidth(size.getWidth());
         }

         if (MinecraftAccessor.getInstance().getWindow().getHeight() != size.getHeight()) {
            MinecraftAccessor.getInstance().getWindow().setHeight(size.getHeight());
         }
      }
   }

   private PictureInPictureManager.Position computeDefaultPipPosition(PictureInPictureManager.Size size) {
      long val = GLFW.glfwGetPrimaryMonitor();
      if (val == 0L) {
         return null;
      } else {
         PictureInPictureManager.Area monitorWorkArea = this.getMonitorWorkArea(val);
         return new PictureInPictureManager.Position(monitorWorkArea.getX() + monitorWorkArea.getWidth() - size.getWidth() - 10, monitorWorkArea.getY() + 10);
      }
   }

   public static void resizeRenderTargetDefault(PictureInPictureManager pictureInPictureManager, PictureInPictureManager.Size size, int idx, Object obj) {
      if ((idx & 1) != 0) {
         size = pictureInPictureManager.computeRenderSize();
      }

      pictureInPictureManager.resizeRenderTarget(size);
   }

   private PictureInPictureManager.Position findSavedPipPosition(PictureInPictureManager.Size size) {
      PictureInPictureManager.Position position = new PictureInPictureManager.Position(ClientGeneralSettings.INSTANCE.getPipWindowX().intValue(), ClientGeneralSettings.INSTANCE.getPipWindowY().intValue());
      PointerBuffer pointerBuffer = GLFW.glfwGetMonitors();
      if (pointerBuffer == null) {
         return null;
      } else {
         PointerBuffer pointerBuffer2 = pointerBuffer;
         int idx = 0;

         for (int i = pointerBuffer2.limit(); idx < i; idx++) {
            PictureInPictureManager.Area monitorWorkArea = this.getMonitorWorkArea(pointerBuffer2.get(idx));
            int index = Math.min(position.getX() + size.getWidth(), monitorWorkArea.getX() + monitorWorkArea.getWidth())
               - Math.max(position.getX(), monitorWorkArea.getX());
            int index2 = Math.min(position.getY() + size.getHeight(), monitorWorkArea.getY() + monitorWorkArea.getHeight())
               - Math.max(position.getY(), monitorWorkArea.getY());
            if (index >= 40 && index2 >= 40) {
               return position;
            }
         }

         return null;
      }
   }

   public static final void restoreWindowsPipCallback(long longVal, PictureInPictureManager.SavedWindowState savedWindowState) {
      INSTANCE.restoreWindowsWindowStyle();
      GLFW.glfwSetWindowAttrib(longVal, 131079, 0);
      Win32WindowController.INSTANCE.exitMiniWindow(((PictureInPictureManager.WindowsWindowState)savedWindowState).getNativeState());
   }

   public static final void applyMacOsWindowStyleCallback(long longVal) {
      INSTANCE.applyMacOsWindowStyle(longVal);
   }

   private PictureInPictureManager.Size computeRenderSize() {
      if (savedSession == null) {
         return fallbackSize;
      } else {
         PictureInPictureManager.SessionState sessionState = savedSession;
         float amount = RangesKt.coerceIn(ClientGeneralSettings.INSTANCE.getPipInternalResolutionScale().floatValue() / 100.0F, 0.25F, 1.0F);
         return new PictureInPictureManager.Size(
            RangesKt.coerceAtLeast(MathKt.roundToInt((float)sessionState.getOriginalFramebufferSize().getWidth() * amount), 320),
            RangesKt.coerceAtLeast(MathKt.roundToInt((float)sessionState.getOriginalFramebufferSize().getHeight() * amount), 240)
         );
      }
   }

   private PictureInPictureManager.Position getCurrentWindowPosition() {
      int[] idxs = new int[1];
      int[] idxs2 = new int[1];
      GLFW.glfwGetWindowPos(MinecraftAccessor.getInstance().getWindow().handle(), idxs, idxs2);
      return new PictureInPictureManager.Position(idxs[0], idxs2[0]);
   }

   private void resizeRenderTarget(PictureInPictureManager.Size size) {
      if (MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget().width != size.getWidth()
         || MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget().height != size.getHeight()) {
         MinecraftAccessor.getInstance().gameRenderer.resize(size.getWidth(), size.getHeight());
      }
   }

   private void saveCurrentPipBounds() {
      long val = MinecraftAccessor.getInstance().getWindow().handle();
      if (GLFW.glfwGetWindowAttrib(val, 131074) != 1 && GLFW.glfwGetWindowAttrib(val, 131080) != 1) {
         PictureInPictureManager.Size currentWindowSize = this.getCurrentWindowSize();
         if (currentWindowSize.getWidth() > 0 && currentWindowSize.getHeight() > 0) {
            PictureInPictureManager.Position currentWindowPosition = this.getCurrentWindowPosition();
            ClientGeneralSettings.INSTANCE.setPipWindowWidth((double)currentWindowSize.getWidth());
            ClientGeneralSettings.INSTANCE.setPipWindowHeight((double)currentWindowSize.getHeight());
            ClientGeneralSettings.INSTANCE.setPipWindowX((double)currentWindowPosition.getX());
            ClientGeneralSettings.INSTANCE.setPipWindowY((double)currentWindowPosition.getY());
         }
      }
   }

   public static final void enterWindowsPipCallback(long longVal, PictureInPictureManager.Position position, PictureInPictureManager.Size size, ObjectRef objectRef) {
      Win32WindowController.INSTANCE.attachWindow(longVal);
      GLFW.glfwSetWindowAttrib(longVal, 131079, 1);
      INSTANCE.applyWindowsWindowStyle();
      Win32WindowController.Rect rect = new Win32WindowController.Rect(
         position.getX(), position.getY(), position.getX() + size.getWidth(), position.getY() + size.getHeight()
      );
      objectRef.element = Win32WindowController.INSTANCE.enterMiniWindow(rect, ClientGeneralSettings.INSTANCE.getPipWindowScalable());
   }

   private PictureInPictureManager.SavedWindowState enterGlfwPip(long longVal, PictureInPictureManager.Position position, PictureInPictureManager.Size size) {
      boolean flag = GLFW.glfwGetWindowAttrib(longVal, 131080) == 1;
      if (flag) {
         GLFW.glfwRestoreWindow(longVal);
      }

      PictureInPictureManager.GlfwWindowState glfwWindowState = new PictureInPictureManager.GlfwWindowState(this.getCurrentWindowPosition(), this.getCurrentWindowSize(), flag);
      GLFW.glfwSetWindowAttrib(longVal, 131077, 0);
      GLFW.glfwSetWindowAttrib(longVal, 131079, 1);
      GLFW.glfwSetWindowAttrib(longVal, 131075, ClientGeneralSettings.INSTANCE.getPipWindowScalable() ? 1 : 0);
      Integer index = NebulaRuntime.getIndex();
      byte sizeDp = 2;
      if (index != null && index == sizeDp) {
         ClientBootstrap.processTaskPrimary(((Runnable) () -> PictureInPictureManager.applyMacOsWindowStyleCallback(longVal)));
      }

      GLFW.glfwSetWindowSize(longVal, size.getWidth(), size.getHeight());
      GLFW.glfwSetWindowPos(longVal, position.getX(), position.getY());
      return glfwWindowState;
   }

   private void restoreWindowsWindowStyle() {
      long nativeWindowHandle = PictureInPictureManager.NativeWindowHandleBridge.getNativeWindowHandle();
      if (nativeWindowHandle != 0L) {
         HWND hwnd = new HWND(Pointer.createConstant(nativeWindowHandle));
         LONG_PTR long_ptr = User32.INSTANCE.GetWindowLongPtr(hwnd, -20);
         long val = long_ptr.longValue() & -524289L;
         User32.INSTANCE.SetWindowLongPtr(hwnd, -20, Pointer.createConstant(val));
         int idx = ((Number)WinNtDll.Companion.getPair().component2()).intValue();
         if (idx >= 22621) {
            WinDwmApi.Companion.getNATIVE_INSTANCE().DwmSetWindowAttribute(hwnd, 38, new IntByReference(WinDwmApi.Dwmapi.Mode.DWMSBT_AUTO.ordinal()), 4);
            WinDwmApi.Companion.getNATIVE_INSTANCE().DwmSetWindowAttribute(hwnd, 33, new IntByReference(WinDwmApi.Dwmapi.PrimaryMode.DWMWCP_DEFAULT.ordinal()), 4);
         }
      }
   }

   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (ClientGeneralSettings.INSTANCE.getPipEnableOnMacroStart() && !active) {
         this.enterPip();
      }
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      if (ClientGeneralSettings.INSTANCE.getPipEnableOnMacroStart() && active) {
         this.exitPip();
      }
   }

   private PictureInPictureManager.Area getMonitorWorkArea(long longVal) {
      AutoCloseable autoCloseable = MemoryStack.stackPush();
      Throwable ex = null;

      PictureInPictureManager.Area area;
      try {
         MemoryStack memoryStack = (MemoryStack)autoCloseable;
         IntBuffer intBuffer = memoryStack.mallocInt(1);
         IntBuffer intBuffer2 = memoryStack.mallocInt(1);
         IntBuffer intBuffer3 = memoryStack.mallocInt(1);
         IntBuffer intBuffer4 = memoryStack.mallocInt(1);
         GLFW.glfwGetMonitorWorkarea(longVal, intBuffer, intBuffer2, intBuffer3, intBuffer4);
         area = new PictureInPictureManager.Area(intBuffer.get(0), intBuffer2.get(0), intBuffer3.get(0), intBuffer4.get(0));
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         AutoCloseableKt.closeFinally(autoCloseable, ex);
      }

      return area;
   }

   public static final void restoreMacOsWindowStyleCallback(long longVal) {
      INSTANCE.restoreMacOsWindowStyle(longVal);
   }

   public static final class GlfwWindowState implements PictureInPictureManager.SavedWindowState {
      public final PictureInPictureManager.Position position;
      public final PictureInPictureManager.Size size;
      public final boolean maximized;

      public final boolean isMaximized() {
         return this.maximized;
      }

      public final PictureInPictureManager.Size getSize() {
         return this.size;
      }

      public final PictureInPictureManager.Position getPosition() {
         return this.position;
      }

      public GlfwWindowState(PictureInPictureManager.Position position2, PictureInPictureManager.Size size2, boolean maximized2) {
         this.position = position2;
         this.size = size2;
         this.maximized = maximized2;
      }
   }

   public interface SavedWindowState {
   }

   public static final class Position {
      public final int x;
      public final int y;

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      public Position(int x2, int y2) {
         this.x = x2;
         this.y = y2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PictureInPictureManager.Position)) {
            return false;
         } else {
            PictureInPictureManager.Position position = (PictureInPictureManager.Position)other;
            return !(this.x != position.x) && (this.y == position.y);
         }
      }

      @Override
      public String toString() {
         return "Position(x=" + this.x + ", y=" + this.y + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.x);
         return idx * 31 + Integer.hashCode(this.y);
      }
   }

   public static final class Size {
      public final int width;
      public final int height;

      public final int getWidth() {
         return this.width;
      }

      public final int getHeight() {
         return this.height;
      }

      public Size(int width2, int height2) {
         this.width = width2;
         this.height = height2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PictureInPictureManager.Size)) {
            return false;
         } else {
            PictureInPictureManager.Size size = (PictureInPictureManager.Size)other;
            return !(this.width != size.width) && (this.height == size.height);
         }
      }

      @Override
      public String toString() {
         return "Size(width=" + this.width + ", height=" + this.height + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.width);
         return idx * 31 + Integer.hashCode(this.height);
      }
   }

   public static final class Area {
      public final int x;
      public final int y;
      public final int width;
      public final int height;

      public final int getX() {
         return this.x;
      }

      public final int getWidth() {
         return this.width;
      }

      public final int getY() {
         return this.y;
      }

      public final int getHeight() {
         return this.height;
      }

      public Area(int x2, int y2, int width2, int height2) {
         this.x = x2;
         this.y = y2;
         this.width = width2;
         this.height = height2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PictureInPictureManager.Area)) {
            return false;
         } else {
            PictureInPictureManager.Area area = (PictureInPictureManager.Area)other;
            if (this.x != area.x) {
               return false;
            } else if (this.y != area.y) {
               return false;
            } else {
               return !(this.width != area.width) && (this.height == area.height);
            }
         }
      }

      @Override
      public String toString() {
         int height2 = this.height;
         int width2 = this.width;
         int y2 = this.y;
         int x2 = this.x;
         return "Area(x=" + x2 + ", y=" + y2 + ", width=" + width2 + ", height=" + height2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.x);
         idx = idx * 31 + Integer.hashCode(this.y);
         idx = idx * 31 + Integer.hashCode(this.width);
         return idx * 31 + Integer.hashCode(this.height);
      }
   }

   public static final class WindowsWindowState implements PictureInPictureManager.SavedWindowState {
      public final Win32WindowController.SavedWindowState nativeState;

      public WindowsWindowState(Win32WindowController.SavedWindowState nativeState2) {
         this.nativeState = nativeState2;
      }

      public final Win32WindowController.SavedWindowState getNativeState() {
         return this.nativeState;
      }
   }

   public static final class SessionState {
      public final PictureInPictureManager.Size originalFramebufferSize;
      public final boolean wasFullscreen;
      public final PictureInPictureManager.SavedWindowState windowState;

      public SessionState(PictureInPictureManager.Size originalFramebufferSize2, boolean wasFullscreen2, PictureInPictureManager.SavedWindowState windowState2) {
         this.originalFramebufferSize = originalFramebufferSize2;
         this.wasFullscreen = wasFullscreen2;
         this.windowState = windowState2;
      }

      public final PictureInPictureManager.Size getOriginalFramebufferSize() {
         return this.originalFramebufferSize;
      }

      public final boolean isWasFullscreen() {
         return this.wasFullscreen;
      }

      public final PictureInPictureManager.SavedWindowState getWindowState() {
         return this.windowState;
      }
   }

   public final static class NativeWindowHandleBridge {
      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xf93820} ({@code Java_zip_nebula_client_IIlllIlllllIllIIIlIllllIIIIIlIllllIllIIllllIllllIlIlIlIIIllIlIlI__00024obliqa})
       * Original Class: {@code zip/nebula/client/IIlllIlllllIllIIIlIllllIIIIIlIllllIllIIllllIllllIlIlIlIIIllIlIlI}
       * @jniSymbol {@code IlIIIllIlllIlllIIlllIIlIllIIlllIlIllIIIlIIIIIllIlIlllIIlIIIIlIll}
       */
      public static final native long getNativeWindowHandle();

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xf93820}
       * JNI Export: {@code Java_zip_nebula_client_IIlllIlllllIllIIIlIllllIIIIIlIllllIllIIllllIllllIlIlIlIIIllIlIlI__00024obliqa}
       * Original Class: {@code zip/nebula/client/IIlllIlllllIllIIIlIllllIIIIIlIllllIllIIllllIllllIlIlIlIIIllIlIlI}
       */
      private static native void $obliqa();
   }
}
