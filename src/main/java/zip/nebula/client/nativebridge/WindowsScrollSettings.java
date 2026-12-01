package zip.nebula.client.nativebridge;

import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import kotlin.Lazy;
import kotlin.LazyKt;

@KeepNative
public interface WindowsScrollSettings extends StdCallLibrary {
   WindowsScrollSettings.User Companion = WindowsScrollSettings.User.INSTANCE;

   boolean SystemParametersInfoW(int idx, int index, IntByReference intByReference, int offset);

   public static final class User {
      public static final WindowsScrollSettings.User INSTANCE = new WindowsScrollSettings.User();
      public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) WindowsScrollSettings.User::resolveUser));

      public final WindowsScrollSettings getWindowsScrollSettings() {
         Lazy lazy = lazyValue;
         return (WindowsScrollSettings)lazy.getValue();
      }

      public static final WindowsScrollSettings resolveUser() {
         return (WindowsScrollSettings)Native.load("user32", WindowsScrollSettings.class);
      }
   }
}
