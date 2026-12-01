package zip.nebula.client.nativebridge;

import com.sun.jna.platform.win32.WinUser.WINDOWPLACEMENT;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Ref.ObjectRef;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.ui.screen.PictureInPictureManager;

public final class BorderlessFullscreenManager {
   public static final BorderlessFullscreenManager INSTANCE = new BorderlessFullscreenManager();
   public static volatile boolean borderlessActive;
   public static WINDOWPLACEMENT savedPlacement;
   public static final boolean CWB_MOD_LOADED = FabricLoader.getInstance().isModLoaded("cwb");

   public final boolean isBorderlessActive() {
      return borderlessActive;
   }

   @JvmStatic
   public static final Win32WindowController.Rect setBorderlessFullscreen(long longVal, boolean flag, int idx, int index, int offset, int step) {
      if (PictureInPictureManager.INSTANCE.isActive()) {
         PictureInPictureManager.INSTANCE.exitPip();
      }

      ObjectRef objectRef = new ObjectRef();
      ClientBootstrap.processTaskPrimary(((Runnable) () -> BorderlessFullscreenManager.applyBorderlessOnMainThread(longVal, flag, offset, step, idx, index, objectRef)));
      borderlessActive = flag;
      return objectRef.element == null ? null : (Win32WindowController.Rect)objectRef.element;
   }

   public static final void applyBorderlessOnMainThread(long longVal, boolean flag, int idx, int index, int offset, int step, ObjectRef objectRef) {
      Win32WindowController.INSTANCE.attachWindow(longVal);
      if (flag) {
         if (GLFW.glfwGetWindowAttrib(longVal, 131080) != 1) {
            GLFW.glfwSetWindowSize(longVal, idx, index);
            GLFW.glfwSetWindowPos(longVal, offset, step);
         }

         savedPlacement = Win32WindowController.INSTANCE.enterBorderlessFullscreen();
      } else {
         if (savedPlacement == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         }

         Win32WindowController.INSTANCE.exitBorderlessFullscreen(savedPlacement);
         savedPlacement = null;
      }

      objectRef.element = Win32WindowController.INSTANCE.getWindowRect();
   }

   @JvmStatic
   public static final boolean isSupported(boolean flag) {
      return (!flag || CWB_MOD_LOADED) && Util.getPlatform() == OS.WINDOWS;
   }
}
