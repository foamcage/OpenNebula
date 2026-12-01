package zip.nebula.client.nativebridge;

import dev.obliqa.ObliqaBootstrapGuard;
import java.io.File;
import java.nio.file.Path;
import java.util.Objects;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.io.FilesKt;
import zip.nebula.client.identity.IdentityService;
public final class CinewireRecorderBridge {
   public static final CinewireRecorderBridge INSTANCE = new CinewireRecorderBridge();
   public static volatile boolean enabled;
   public static String label;

   public static String getLabel() {
      return label;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf95390} ({@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    * @jniSymbol {@code llIlIIIIlllllIlIIIllIllIIIlIIIlllIIlIIIIIIIlllIIIIlIIlIllIlIllll}
    */
   private final native Object computeNativeContinuation(Continuation continuation);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf95390} ({@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    * @jniSymbol {@code llIllIIlIIIlIIIIIIllIIIIIIlIllIlIIIlIllIIllIIIlIllIlllllIIIlIlll}
    */
   public final native boolean checkNativeCount(int idx, int index);

   public static final Object executeAsync(CinewireRecorderBridge cinewireRecorderBridge, Continuation continuation) {
      return cinewireRecorderBridge.computeNativeContinuation(continuation);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf95390} ({@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    * @jniSymbol {@code lIIIIlllIllIIllIIlllIIIIIIIIIlIllIIIlIlIllIlIIIllIllIIlIIIIIIlIl}
    */
   public final native String computeNativeLabel(String str);

   public static void setLabel(String str) {
      label = str;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf95390} ({@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    * @jniSymbol {@code lIlIlIIIIIllIllIIllIIllIIlIllIlIlIIlIlllIlIIlllIIIIlIllIlllIlIIl}
    */
   public final native void runNativeAction();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf95390} ({@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    * @jniSymbol {@code IlIIlllIllIllIIlIIlIIlIIllIlIlIIllIlIlllIlllIllIIlIlIIIlIIIllIlI}
    */
   private final native void executeNativePath(Path path, Path path2, String str);

   public final void applyTimestamp(long longVal) {
      if (this.isEnabled()) {
         NativeBridge.nativeNotifySessionEpoch(longVal);
      }
   }

   public final boolean isEnabled() {
      if (!enabled) {
         IdentityService.INSTANCE.awaitBootstrapComplete();
      }

      return enabled;
   }

   private static final boolean matchesLabel(String str, String str2, File file) {
      return file.isFile() && Objects.equals(FilesKt.getExtension(file), str) && !Objects.equals(file.getName(), str2);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      setLabel("xb34z");
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf95390}
    * JNI Export: {@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf95390} ({@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    * @jniSymbol {@code llIlIIIlIIIlIlllIllIIlIIIIIllIlllIIIllIlIllIlIIlIlIIIlIlllIlIIll}
    */
   public final native Object computeNativeContinuationPrimary(Continuation continuation);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf95390} ({@code Java_zip_nebula_client_IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllllIlIIIIIIlIIllllllIIlllllllIIlIIllIllIlllllllIIlllIIIIIlII}
    * @jniSymbol {@code lIlllIllllIlIIlllIIllIlIlllllIllllllIIlIIlIlllIIIIllllIIlIIIllIl}
    */
   public final native void executeNativeLabel(String str);

   public static final class AsyncTask extends ContinuationImpl {
      public Object coroutineSlot;
      public Object coroutineSlotPrimary;
      public Object coroutineSlotSecondary;
      public Object coroutineSlotFallback;
      public Object coroutineSlotExtra;
      public Object coroutineSlotAux;
      public Object coroutineSlotNext;
      public Object result;
      public final CinewireRecorderBridge this$0;
      public int coroutineLabel;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabel |= Integer.MIN_VALUE;
         return CinewireRecorderBridge.executeAsync(this.this$0, this);
      }

      public AsyncTask(CinewireRecorderBridge this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }

   public static final class AsyncTaskPrimary extends ContinuationImpl {
      public Object result;
      public final CinewireRecorderBridge this$0;
      public int coroutineLabel;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabel |= Integer.MIN_VALUE;
         return this.this$0.computeNativeContinuationPrimary(this);
      }

      public AsyncTaskPrimary(CinewireRecorderBridge this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }
}
