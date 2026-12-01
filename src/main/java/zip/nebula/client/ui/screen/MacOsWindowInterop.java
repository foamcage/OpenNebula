package zip.nebula.client.ui.screen;

import androidx.compose.runtime.internal.StabilityInferred;
import org.lwjgl.glfw.GLFWNativeCocoa;
import zip.nebula.client.nativebridge.ObjC;
import zip.nebula.client.util.math.CooldownTimer;

public final class MacOsWindowInterop {
   public static final MacOsWindowInterop INSTANCE = new MacOsWindowInterop();

   public final long transformTimestamp(long longVal) {
      return GLFWNativeCocoa.glfwGetCocoaWindow(longVal);
   }

   public final long resolveStyleMask(long longVal) {
      return this.transformTimestamp(longVal, "styleMask");
   }

   public final void applyTimestamp(long longVal, long longVal2) {
      ObjC.Companion.getObjC().objc_msgSend(longVal, this.resolveTimestampForLabel("setStyleMask:"), longVal2);
   }

   public final void applyTimestampAlt(long longVal, double doubleVal) {
      ObjC.Companion.getObjC().objc_msgSend(longVal, this.resolveTimestampForLabel("setAlphaValue:"), doubleVal);
   }

   public final boolean canHandleTimestamp(long longVal) {
      long val = this.transformTimestamp(ObjC.Companion.getObjC().objc_getClass("NSApplication"), "sharedApplication");
      long val2 = this.transformTimestamp(val, "currentEvent");
      if (val2 != 0L && this.transformTimestamp(val2, "type") == 1L && this.transformTimestamp(val2, "window") == longVal) {
         ObjC.Companion.getObjC().objc_msgSend(longVal, this.resolveTimestampForLabel("performWindowDragWithEvent:"), val2);
         return true;
      } else {
         return false;
      }
   }

   public final long resolveCGLContextObj(long longVal) {
      return this.transformTimestamp(longVal, "CGLContextObj");
   }

   private long transformTimestamp(long longVal, String str) {
      return ObjC.Companion.getObjC().objc_msgSend(longVal, this.resolveTimestampForLabel(str));
   }

   private long resolveTimestampForLabel(String str) {
      return ObjC.Companion.getObjC().sel_registerName(str);
   }
}
