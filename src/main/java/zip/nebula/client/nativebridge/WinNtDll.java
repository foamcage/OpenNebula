package zip.nebula.client.nativebridge;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import dev.obliqa.ObliqaBootstrapGuard;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;

@KeepNative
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

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfb1a30} ({@code Java_zip_nebula_client_MyNtDll_00024IlllllllllIlIIlIlIlIlIIllIIIlIlIlIIlIIIIIlllIIIllllIlIIlIIlIlIIl__00024obliqa})
       * Original Class: {@code zip/nebula/client/MyNtDll$IlllllllllIlIIlIlIlIlIIllIIIlIlIlIIlIIIIIlllIIIllllIlIIlIIlIlIIl}
       * @jniSymbol {@code IIIllIIlIllIIlIlIIlIllIlIllIIIIIIlllIIllIIllllIllIlllIIIlIIlllIl}
    */
      private final native Pair queryNtVersionNumbers();

      public static final Pair resolvePair() {
         return INSTANCE.queryNtVersionNumbers();
      }

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfb1a30}
       * JNI Export: {@code Java_zip_nebula_client_MyNtDll_00024IlllllllllIlIIlIlIlIlIIllIIIlIlIlIIlIIIIIlllIIIllllIlIIlIIlIlIIl__00024obliqa}
       * Original Class: {@code zip/nebula/client/MyNtDll$IlllllllllIlIIlIlIlIlIIllIIIlIlIlIIlIIIIIlllIIIllllIlIIlIIlIlIIl}
       */
      private static native void $obliqa();
   }
}
