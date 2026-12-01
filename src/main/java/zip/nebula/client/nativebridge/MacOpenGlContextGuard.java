package zip.nebula.client.nativebridge;

import com.sun.jna.Function;
import java.util.Locale;
import kotlin.ResultKt;
import kotlin.jvm.JvmStatic;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.ui.screen.MacOsWindowInterop;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class MacOpenGlContextGuard {
   public static final MacOpenGlContextGuard INSTANCE = new MacOpenGlContextGuard();
   public static final boolean IS_MAC_OS;
   public static volatile boolean hookInstalled;
   public static volatile Function originalUpdateFunction;
   public static final ObjCVoidMethod UPDATE_CALLBACK;

   @JvmStatic
   public static final void installHookIfSupported() {
      if (!hookInstalled && IS_MAC_OS) {
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private final void handleContextUpdate(long longVal, long longVal2) {
      if (originalUpdateFunction != null) {
         Function function = originalUpdateFunction;

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(MacOsWindowInterop.INSTANCE.resolveCGLContextObj(longVal));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Long longVal3 = 0L;
         long longVal4 = ((Number)(KotlinResultUtils.isFailure(obj) ? longVal3 : obj)).longValue();
         if (longVal4 != 0L) {
            MacOpenGL.Companion.getMacOpenGL().CGLLockContext(longVal4);
         }

         boolean flag = false /* VF: Semaphore variable */;

         label98: {
            try {
               flag = true;
               Object[] objs = new Object[]{longVal, longVal2};
               function.invokeVoid(objs);
               flag = false;
               break label98;
            } catch (Throwable throwable2) {
               NebulaClient.INSTANCE.getLOGGER().error("-[NSOpenGLContext update] failed", throwable2);
               flag = false;
            } finally {
               if (flag) {
                  if (longVal4 != 0L) {
                     MacOpenGL.Companion.getMacOpenGL().CGLUnlockContext(longVal4);
                  }
               }
            }

            if (longVal4 != 0L) {
               MacOpenGL.Companion.getMacOpenGL().CGLUnlockContext(longVal4);
            }

            return;
         }

         if (longVal4 != 0L) {
            MacOpenGL.Companion.getMacOpenGL().CGLUnlockContext(longVal4);
         }
      }
   }

   @JvmStatic
   public static final void runWithLockedContext(Runnable task) {
      if (!hookInstalled) {
         task.run();
      } else {
         MacOpenGL macOpenGL = MacOpenGL.Companion.getMacOpenGL();
         long longVal = macOpenGL.CGLGetCurrentContext();
         if (longVal == 0L) {
            task.run();
         } else {
            macOpenGL.CGLLockContext(longVal);

            try {
               task.run();
            } finally {
               macOpenGL.CGLUnlockContext(longVal);
            }
         }
      }
   }

   static {

      Object obj;
      try {
         obj = KotlinResultUtils.of(KotlinReflectBridge.StringsKt_startsWith$default(System.getProperty("os.name").toLowerCase(Locale.ROOT), "mac", false, 2, null));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Boolean boolVal = false;
      IS_MAC_OS = (Boolean)(KotlinResultUtils.isFailure(obj) ? boolVal : obj);
      UPDATE_CALLBACK = ((ObjCVoidMethod) MacOpenGlContextGuard::dispatchContextUpdate);
   }

   public static final void dispatchContextUpdate(long longVal, long longVal2) {
      INSTANCE.handleContextUpdate(longVal, longVal2);
   }
}
