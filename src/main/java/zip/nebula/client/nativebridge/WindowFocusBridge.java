package zip.nebula.client.nativebridge;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.player.MinecraftAccessor;

@StabilityInferred(
   parameters = 1
)
public final class WindowFocusBridge {
   public static final WindowFocusBridge INSTANCE = new WindowFocusBridge();
   public static volatile boolean isFocusRequestInFlight;
   public static int guardToken;

   public final boolean isWindowFocused() {
      return MinecraftAccessor.getInstance().isWindowActive();
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfaae40} ({@code Java_zip_nebula_client_IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll}
    * @jniSymbol {@code IIIllIlIllIIIlIlllIIIlIlIlIIlIllllllIIIIllllIIIllllIllIIIIIIIIIl}
    */
   public final native void bringWindowToFront();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfaae40} ({@code Java_zip_nebula_client_IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll}
    * @jniSymbol {@code IIIIIlIlIlllllllIIIIlllllllllllIIlIlIllIIIlllIIIlIIIllIlllIIlIlI}
    */
   private final native void bringWindowToFrontPrimaryOs();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfaae40} ({@code Java_zip_nebula_client_IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll}
    * @jniSymbol {@code IIllIlllIIIlIIllIIIIllIIlllIIIlIlIllIIlllIlllIlIlIllllIIlIllIIll}
    */
   private final native void bringWindowToFrontFallbackOs();

   private static final void executeBringToFront() {
      try {
         Integer index = NebulaRuntime.getIndex();
         byte byteVal = 1;
         if (index != null && index == byteVal) {
            INSTANCE.bringWindowToFrontPrimaryOs();
         } else {
            INSTANCE.bringWindowToFrontFallbackOs();
         }
      } catch (Exception ex) {
         NebulaClient.INSTANCE.getLOGGER().error("Failed to bring window to front: " + ex.getMessage());
      } finally {
         isFocusRequestInFlight = false;
      }
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      setGuardToken(0);
   }

   public static void setGuardToken(int idx) {
      guardToken = idx;
   }

   public static int getGuardToken() {
      return guardToken;
   }

   public static int getGuardSeed() {
      return 18;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfaae40}
    * JNI Export: {@code Java_zip_nebula_client_IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlllIIlIIlIllIlIlIIIlIIIIllIIlIIIIllIIIIIlIIllIlIlIIlllllllllIll}
    */
   private static native void $obliqa();
}
