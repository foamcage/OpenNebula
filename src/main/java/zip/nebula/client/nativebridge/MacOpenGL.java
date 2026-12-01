package zip.nebula.client.nativebridge;

import com.sun.jna.Library;
import com.sun.jna.Native;
import kotlin.Lazy;
import kotlin.LazyKt;

@KeepNative
public interface MacOpenGL extends Library {
   MacOpenGL.SystemLibrary Companion = MacOpenGL.SystemLibrary.INSTANCE;

   long CGLGetCurrentContext();

   int CGLLockContext(long longVal);

   int CGLUnlockContext(long longVal);

   public static final class SystemLibrary {
      public static final MacOpenGL.SystemLibrary INSTANCE = new MacOpenGL.SystemLibrary();
      public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) MacOpenGL.SystemLibrary::resolveMacOpenGL));

      public final MacOpenGL getMacOpenGL() {
         Lazy lazy = lazyValue;
         return (MacOpenGL)lazy.getValue();
      }

      public static final MacOpenGL resolveMacOpenGL() {
         return (MacOpenGL)Native.load("/System/Library/Frameworks/OpenGL.framework/OpenGL", MacOpenGL.class);
      }
   }
}
