package zip.nebula.client.nativebridge;

import com.sun.jna.Library;
import com.sun.jna.Native;
import kotlin.Lazy;
import kotlin.LazyKt;

@KeepNative
public interface ObjC extends Library {
   ObjC.Objc Companion = ObjC.Objc.INSTANCE;

   long objc_getClass(String str);

   long sel_registerName(String str);

   long class_getInstanceMethod(long longVal, long longVal2);

   long method_getImplementation(long longVal);

   long method_setImplementation(long longVal, ObjCVoidMethod objCVoidMethod);

   long objc_msgSend(long longVal, long longVal2);

   long objc_msgSend(long longVal, long longVal2, long longVal3);

   long objc_msgSend(long longVal, long longVal2, double doubleVal);

   public static final class Objc {
      public static final ObjC.Objc INSTANCE = new ObjC.Objc();
      public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) ObjC.Objc::resolveObjc));

      public final ObjC getObjC() {
         Lazy lazy = lazyValue;
         return (ObjC)lazy.getValue();
      }

      public static final ObjC resolveObjc() {
         return (ObjC)Native.load("objc", ObjC.class);
      }
   }
}
