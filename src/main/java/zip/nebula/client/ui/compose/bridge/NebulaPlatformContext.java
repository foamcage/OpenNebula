package zip.nebula.client.ui.compose.bridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.ui.UiMediaScope;
import androidx.compose.ui.autofill.AutofillManager;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.hapticfeedback.HapticFeedback;
import androidx.compose.ui.input.InputMode;
import androidx.compose.ui.input.InputModeManager;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.platform.AccessibilityManager;
import androidx.compose.ui.platform.Clipboard;
import androidx.compose.ui.platform.PlatformArchitectureComponentsOwner;
import androidx.compose.ui.platform.PlatformContext;
import androidx.compose.ui.platform.PlatformContext.RootForTestListener;
import androidx.compose.ui.platform.PlatformContext.SemanticsOwnerListener;
import androidx.compose.ui.platform.PlatformDragAndDropManager;
import androidx.compose.ui.platform.PlatformOutOfFrameExecutor;
import androidx.compose.ui.platform.PlatformPrefetchScheduler;
import androidx.compose.ui.platform.PlatformScreenReader;
import androidx.compose.ui.platform.PlatformTextInputMethodRequest;
import androidx.compose.ui.platform.PlatformWindowInsets;
import androidx.compose.ui.platform.SoundEffect;
import androidx.compose.ui.platform.TaskDispatchers;
import androidx.compose.ui.platform.TextToolbar;
import androidx.compose.ui.platform.UriHandler;
import androidx.compose.ui.platform.ViewConfiguration;
import androidx.compose.ui.platform.WindowInfo;
import androidx.compose.ui.text.font.FontFamily.Resolver;
import androidx.compose.ui.text.font.FontFamilyResolver_sikioKt;
import androidx.compose.ui.text.input.PlatformTextInputService;
import androidx.compose.ui.text.intl.LocaleList;
import kotlin.coroutines.Continuation;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.coroutines.CoroutineDispatcher;
import kotlinx.coroutines.Dispatchers;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.ui.compose.adapter.InputModeManagerAdapter;
import zip.nebula.client.ui.render.world.RenderTargetHandles;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class NebulaPlatformContext implements PlatformContext {
   public final WindowInfo windowInfo = new NebulaPlatformContext.NebulaWindowInfo();
   public final InputModeManager inputModeManager = new NebulaPlatformContext.NebulaInputModeManager();
   public final PlatformScreenReader platformScreenReader = new NebulaPlatformContext.NebulaScreenReader(false);
   public final Clipboard clipboard = ComposeSceneManager.getCLIPBOARD_BRIDGE();
   public final UriHandler uriHandler = ComposeSceneManager.getURI_HANDLER();
   public final Resolver resolver;
   public final TaskDispatchers taskDispatchers;
   public PointerIcon pointerIcon;
   public static final Resolver activeResolver = FontFamilyResolver_sikioKt.createFontFamilyResolver();

   @Override
   public Clipboard getClipboard() {
      return this.clipboard;
   }

   @Override
   public Resolver getFontFamilyResolver() {
      return this.resolver;
   }












   @Override
   public PlatformScreenReader getScreenReader() {
      return this.platformScreenReader;
   }




   @Override
   public InputModeManager getInputModeManager() {
      return this.inputModeManager;
   }







   @Override
   public UriHandler getUriHandler() {
      return this.uriHandler;
   }

   @Override
   public TaskDispatchers getTaskDispatchers() {
      return this.taskDispatchers;
   }

   @Override
   public void setPointerIcon(PointerIcon pointerIcon2) {
      this.pointerIcon = pointerIcon2;
   }

   @Override
   public WindowInfo getWindowInfo() {
      return this.windowInfo;
   }


   public long convertLocalToScreenPosition_MK_Hz9U(long longVal) {
      return KotlinReflectBridge.super_PlatformContext_convertLocalToScreenPosition_MK_Hz9U(this, longVal);
   }


   public long convertLocalToWindowPosition_MK_Hz9U(long longVal) {
      return KotlinReflectBridge.super_PlatformContext_convertLocalToWindowPosition_MK_Hz9U(this, longVal);
   }


   public long convertScreenToLocalPosition_MK_Hz9U(long longVal) {
      return KotlinReflectBridge.super_PlatformContext_convertScreenToLocalPosition_MK_Hz9U(this, longVal);
   }

   public long convertWindowToLocalPosition_MK_Hz9U(long longVal) {
      return KotlinReflectBridge.super_PlatformContext_convertWindowToLocalPosition_MK_Hz9U(this, longVal);
   }

   public final PointerIcon getPointerIcon() {
      return this.pointerIcon;
   }



   public NebulaPlatformContext() {
      this.resolver = activeResolver;
      this.taskDispatchers = new TaskDispatchers() {
         public final CoroutineDispatcher defaultDispatcher = Dispatchers.getDefault();
         public final CoroutineDispatcher ioDispatcher = Dispatchers.getIO();

         @Override
         public CoroutineDispatcher getDefault() {
            return this.defaultDispatcher;
         }

         @Override
         public CoroutineDispatcher getIO() {
            return this.ioDispatcher;
         }
      };
      this.pointerIcon = PointerIcon.Companion.getDefault();
   }

   @Override
   public boolean requestFocus() {
      GLFW.glfwFocusWindow(RenderTargetHandles.getWINDOW_HANDLE());
      return GLFW.glfwGetWindowAttrib(RenderTargetHandles.getWINDOW_HANDLE(), 131073) == 1;
   }


   public final static class NebulaWindowInfo implements WindowInfo {
      public long getContainerDpSize_MYxV2XQ() {
         return KotlinReflectBridge.super_WindowInfo_getContainerDpSize_MYxV2XQ(this);
      }

      @Override
      public boolean isWindowFocused() {
         return GLFW.glfwGetWindowAttrib(RenderTargetHandles.getWINDOW_HANDLE(), 131073) == 1;
      }

      public long getContainerSize_YbymL2g() {
         int width = RenderTargetHandles.getMAIN_RENDER_TARGET().width;
         int height = RenderTargetHandles.getMAIN_RENDER_TARGET().height;
         return ComposeUnits.intSize((long)width << 32 | (long)height & 4294967295L);
      }

      public int getKeyboardModifiers_k7X9c1A() {
         boolean isWindowInfo = this.isWindowInfo(341, 345);
         boolean isWindowInfo2 = this.isWindowInfo(340, 344);
         boolean isWindowInfo3 = this.isWindowInfo(342, 346);
         boolean isWindowInfo4 = this.isWindowInfo(343, 347);
         boolean flag = GLFW.glfwGetKey(RenderTargetHandles.getWINDOW_HANDLE(), 280) == 1;
         boolean matched = GLFW.glfwGetKey(RenderTargetHandles.getWINDOW_HANDLE(), 281) == 1;
         boolean matched2 = GLFW.glfwGetKey(RenderTargetHandles.getWINDOW_HANDLE(), 282) == 1;
         return ComposeUiReflectBridge.PointerEvent_skikoKt_PointerKeyboardModifiers$default(isWindowInfo, isWindowInfo4, isWindowInfo3, isWindowInfo2, false, false, false, flag, matched, matched2, 112, null);
      }

      private boolean isWindowInfo(int idx, int index) {
         return GLFW.glfwGetKey(RenderTargetHandles.getWINDOW_HANDLE(), idx) == 1 || GLFW.glfwGetKey(RenderTargetHandles.getWINDOW_HANDLE(), index) == 1;
      }
   }

   public final static class NebulaScreenReader implements PlatformScreenReader {
      public final boolean active;

      public NebulaScreenReader(boolean active2) {
         this.active = active2;
      }

      @Override
      public boolean isActive() {
         return this.active;
      }
   }

   public final static class NebulaInputModeManager extends InputModeManagerAdapter {
      public final int counter = ComposeUiReflectBridge.InputMode$Companion_getKeyboard_aOaMEAU(InputMode.Companion);

      public int getInputMode_aOaMEAU() {
         return this.counter;
      }

      public boolean requestInputMode_iuPiT84(int idx) {
         return ComposeUiReflectBridge.InputMode_equals_impl0(idx, ComposeUiReflectBridge.InputMode$Companion_getKeyboard_aOaMEAU(InputMode.Companion));
      }
   }
}
