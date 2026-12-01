package zip.nebula.client.nativebridge;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;

public interface WinNtDll extends Library {
   WinNtDll.Ntdll Companion = WinNtDll.Ntdll.INSTANCE;

   void RtlGetNtVersionNumbers(IntByReference intByReference, IntByReference intByReference2, IntByReference intByReference3);

   public static final class Ntdll {
      public static final WinNtDll.Ntdll INSTANCE = new WinNtDll.Ntdll();
      public static final WinNtDll NATIVE_INSTANCE = (WinNtDll)Native.load("ntdll", WinNtDll.class);
      public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) WinNtDll.Ntdll::resolvePair));

      public final Pair getPair() {
         Lazy lazy = lazyValue;
         return (Pair)lazy.getValue();
      }

      private final Pair queryNtVersionNumbers() {
         return null;
      }

      public static final Pair resolvePair() {
         return INSTANCE.queryNtVersionNumbers();
      }

}
}
