package zip.nebula.client.nativebridge;

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.invoke.MethodType;
import java.util.Objects;
import zip.nebula.client.network.ws.BackendConnectionManager;

/**
 * Native JNI bridge for the Nebula Rust provider ({@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp}), Hyperlane, and Cinewire.
 * Native-binding compatibility note: original obfuscated binary class name is {@code zip/nebula/client/IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}.
 * All native method names are intentionally preserved verbatim for JNI {@code RegisterNatives} compatibility.
 */
@KeepNative
public class NativeBridge {
   @KeepNative
   public static long timestamp;
   public static String text;

   static {
      if (getText() != null) {
         setText("EPLoO");
      }

      timestamp = 235895623128562275L;
   }

   /**
    * Native provider binding [0] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13ed640} (size {@code 0xc376})
    * SHA-256: {@code 2293523e62ee3f62f8c99a3a67859f7ac3f7c77250a9c34e42be3550f6552ddc}
    * JNI Signature: {@code ([B)V}
    * @jniSymbol {@code IIlIlIlIIIllIIllIIIIllIIlIllIllIlIlIlIllIlIIIllIllIllIIlIIllIllI}
    */
   @KeepNative
   public static native void nativeSendBackendFrame(byte[] byteVals);

   /**
    * Native provider binding [1] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x14c7050} (size {@code 0x231a})
    * SHA-256: {@code 1c1862ae19da2e14ff620c0ca557a47c2d3ed34088129559c7fd14af91a97a35}
    * JNI Signature: {@code ()V}
    * @jniSymbol {@code IlIIIlIIllIlIlIIIIlIIIIllllIlIlllIlIlIIIIlIlllIIIllIllIIlIIlIlI}
    */
   @KeepNative
   public static native void nativeMediaPlayPause();

   /**
    * Native provider binding [2] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x141a490} (size {@code 0x19779})
    * SHA-256: {@code 3b5a76fcdc0b5f9a0b27208270413caaf831de28b68c4b5a8862409c83338740}
    * JNI Signature: {@code (Ljava/lang/String;)Z}
    * @jniSymbol {@code llIIlIlIIllIIlIlIIllIIlIlIIllIIlIlIIllIIlIlIIllIIlIlIIllIIlIlII}
    */
   @KeepNative
   public static native boolean nativeCheckRuntimeFeature(String str);

   /**
    * Native provider binding [3] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x1443090} (size {@code 0x29c4})
    * SHA-256: {@code d2699bef59f82da3784218e0e3c4628885f421846b77122eef1801152d072316}
    * JNI Signature: {@code (J)V}
    * @jniSymbol {@code IlIlIIllIllIIllIlIIIllIIIIlllIlIIlIIllllIIIIlIllIIIlllIIlIlIlII}
    */
   @KeepNative
   public static native void nativeSetBackendTimeout(long longVal);

   /**
    * Native bridge stub bound dynamically via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} / {@code cinewire.dll} ({@code JNI_OnLoad})
    * Original JNI class: {@code zip/nebula/client/IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}
    * @jniSymbol {@code llIllIIllIIIlllIIlllIIllIlllIlIlllIlIIllIllIIllIIIllIIIlllIllIIl}
    */
   @KeepNative
   public static native void nativeRegisterCallbackTarget(Object obj);

   /**
    * Native bridge stub bound dynamically via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} / {@code cinewire.dll} ({@code JNI_OnLoad})
    * Original JNI class: {@code zip/nebula/client/IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}
    * @jniSymbol {@code lIIIIlIlIlIllllllIllIIIlllIlIIllIlllIlIIIIIlIIlIlIIllIIlIlIllIll}
    */
   @KeepNative
   public static native void nativeStartRuntimeBridge();

   /**
    * Native provider binding [4] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x14afd00} (size {@code 0xae2f})
    * SHA-256: {@code f6b29be3d6b5cfa3104b095f5273d7524f3798ab97fc62c6448120a3ec62d9bf}
    * JNI Signature: {@code ()Ljava/lang/String;}
    * @jniSymbol {@code IllIlllIIIlIlIIlIIllIIIllIllllIlIlIlIIIIIlllIllIIlllIlllllIlIll}
    */
   @KeepNative
   public static native String nativeQueryMediaMetadataJson();

   /**
    * Native provider binding [5] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13dcee0} (size {@code 0x283c})
    * SHA-256: {@code d09a59ec32c4296435765e343d804464f51383585242d1415ff977f87f548737}
    * JNI Signature: {@code ()[B}
    * @jniSymbol {@code IlIllllIIlIllIIlllIIlIIlllIlIIlllIllIIlllIlIIlIllIlllIIlIlIllIIl}
    */
   @KeepNative
   public static native byte[] nativeGetIdentitySessionBytes();

   public static String getText() {
      return text;
   }

   @KeepNative
   public static void onNativeBackendFrame(byte[] byteVals) {
      BackendConnectionManager.processCompletionCallback(((Runnable) () -> NativeBridge.dispatchBackendFrameLambda(byteVals)));
   }

   @KeepNative
   public static void onNativeBackendDisconnected() {
      BackendConnectionManager.INSTANCE.setEnabled(true);
   }

   /**
    * Native provider binding [6] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13e6340} (size {@code 0x327f})
    * SHA-256: {@code 4f39e7f45140a0b15247cf806eddd3d59e5155dde8487181f9bacc0d6cfb75d2}
    * JNI Signature: {@code ()V}
    * @jniSymbol {@code IlIIIllIIIllIlllllIIIlllIIlIlIIlIlIllIllIIIllIIlIllIIIIIllIlIllI}
    */
   @KeepNative
   public static native void nativeStopMediaWatcher();

   /**
    * Native provider binding [7] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x14c4ec0} (size {@code 0x218e})
    * SHA-256: {@code de01f43234c6143006f25b9193acb3beb7af572afc7cc5bf2dc86104f25b5304}
    * JNI Signature: {@code ()V}
    * @jniSymbol {@code lllIlIlIlIIIlIIIIlIlIIlIlIlIllIIIllllIlIlIIlIIlIIIlllIllIIllIII}
    */
   @KeepNative
   public static native void nativeMediaNextTrack();

   /**
    * Native provider binding [8] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x14c2e20} (size {@code 0x20a0})
    * SHA-256: {@code 0e101e48450a61cff2835b19fea120964cfbb9e94c0886141930ab6294ed1ff7}
    * JNI Signature: {@code ()V}
    * @jniSymbol {@code llIIIIIIlIlllIllIIIlIIIllllIlIIIIlIIlIlIlllIllIIIlIlllIlIIIIllI}
    */
   @KeepNative
   public static native void nativeMediaPreviousTrack();

   /**
    * Native provider binding [9] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13f99c0} (size {@code 0x199a})
    * SHA-256: {@code 8854d19cbcb2d1c24f286fe81830a2535fef9ccc2f31cd4c62712d9a03504548}
    * JNI Signature: {@code (Z)V}
    * @jniSymbol {@code lIIlIIllIlllllIlIIIIllIlIIIIIlIllIlIIlIIllIlIlllIlIIIlIllIIlIlI}
    */
   @KeepNative
   public static native void nativeSetBridgeVerbose(boolean flag);

   /**
    * Native Hyperlane attachment entry point registered via JNI {@code RegisterNatives}.
    * DLL: {@code hyperlane-windows-x86_64.dll}
    * Exports: {@code JNI_OnLoad} (RVA {@code 0x1380}), {@code hl_att} (RVA {@code 0x309020})
    * @jniSymbol {@code llIIlIIIllIlIllIIIIlIllllIIIIIlIlllllIlIllllllllIllIIllIIIllllII}
    */
   @KeepNative
   public static native byte[] nativeExecuteBinaryRequest(int idx, byte[] byteVals);

   /**
    * Native provider binding [10] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x14358b0} (size {@code 0x2888})
    * SHA-256: {@code c1422de73f448362479ddb944b6a3bae77f1345a6db01abb5c332ba8a887ed01}
    * JNI Signature: {@code (D)V}
    * @jniSymbol {@code IIIIlllIIIIIllIIIIIlIIlIIIlIlllIIlIIIllIlIIIlIlIlIllIlIIIlIIIlI}
    */
   @KeepNative
   public static native void nativeSetRotationScale(double doubleVal);

   public static void dispatchBackendFrameLambda(byte[] byteVals) {
      BackendConnectionManager.INSTANCE.handleIncomingBinaryFrame(byteVals);
   }

   /**
    * Native provider binding [11] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x143bc90} (size {@code 0x73f8})
    * SHA-256: {@code 7df787a9b11fc67a767eb5fa7a80d462c7e330d777e38d614641cace23e972b1}
    * JNI Signature: {@code (Ljava/lang/Object;)V}
    * @jniSymbol {@code IIllIIIlIlllIIlIIllIIIIlIIlIlllIllIlllIlIIIIIllIllIlIllIIlIIIll}
    */
   @KeepNative
   public static native void nativeUnregisterCallbackTarget(Object obj);

   /**
    * Native provider binding [12] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x1438140} (size {@code 0x3b46})
    * SHA-256: {@code 690cd6852cb58caec0662e573cf6ca7e345af05e66a9177c40fe8ec8006f375e}
    * JNI Signature: {@code (I)V}
    * @jniSymbol {@code IlIllIlIlllIlIlIIIllIIIllIIIllIlIlIIIllIIlIlIIllllIlIlIIlIIIlII}
    */
   @KeepNative
   public static native void nativeSetTransportMode(int idx);

   /**
    * Native provider binding [13] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13e95c0} (size {@code 0x4073})
    * SHA-256: {@code 9908a48e6717f4fffef3be5af1506af8a4b4f8dedf78721532867586845419d7}
    * JNI Signature: {@code (D)V}
    * @jniSymbol {@code llIIlllIIlIIllIIIIllllIlIIIlIIIIIIIlIlIlIIlIlIlIIIlllllIIIIIIll}
    */
   @KeepNative
   public static native void nativeSetSmoothingFactor(double doubleVal);

   /**
    * Native provider binding [14] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x1433c10} (size {@code 0x1c9e})
    * SHA-256: {@code ff7af86d6a173396252ace33dec46613bccea0f1e88878d5eb26dcd70befba5b}
    * JNI Signature: {@code (D)V}
    * @jniSymbol {@code lIllIlIIIIIlIlllIIIlIIIlIlIllIlIIlIIlIlllllIIllIIIlIlIIlllIlIIl}
    */
   @KeepNative
   public static native void nativeSetPredictionScale(double doubleVal);

   /**
    * Native bridge stub bound dynamically via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} / {@code cinewire.dll} ({@code JNI_OnLoad})
    * Original JNI class: {@code zip/nebula/client/IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}
    * @jniSymbol {@code lIIIIlIlIlIIllllllIIllIIIlllIlIIllIlllIlIIIIIlIIlIlIIllIIlllllII}
    */
   @KeepNative
   public static native void nativeNotifySessionEpoch(long longVal);

   public static void setText(String str) {
      text = str;
   }

   @KeepNative
   public static void onNativeBackendConnected() {
      Objects.requireNonNull(BackendConnectionManager.INSTANCE);
      BackendConnectionManager.processCompletionCallback(((Runnable) () -> (BackendConnectionManager.INSTANCE).processTargetSecondary()));
   }

   /**
    * Native provider binding [15] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x14aeeb0} (size {@code 0xe4c})
    * SHA-256: {@code ea0402534049ec4144789499ed17451e0e9bbf55ee9d7874d6c79d5cc03b8c4b}
    * JNI Signature: {@code (J)V}
    * @jniSymbol {@code IIlIIllIlIllIIIlIIIlllIIllIllIIIlIlllIIlIlIIIllIIlllIIlIlIlIIlII}
    */
   @KeepNative
   public static native void nativeUpdateHeartbeatTimestamp(long longVal);

   /**
    * Native bridge stub bound dynamically via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} / {@code cinewire.dll} ({@code JNI_OnLoad})
    * Original JNI class: {@code zip/nebula/client/IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}
    * @jniSymbol {@code lIIIIlIlIlIIlIlIllIIllIIIlllIlIIllIlllIlIIIIIlIIlIlIIllIIlIlIlll}
    */
   @KeepNative
   public static native long nativeQueryServerEpoch();

   /**
    * Native provider binding [16] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13fb360} (size {@code 0x232c})
    * SHA-256: {@code 36bd364375a0884a27deec3650beebf0a0d92312d02eabbca48d3de919909a83}
    * JNI Signature: {@code ()Z}
    * @jniSymbol {@code IlIIIllIIIllIlllllIIIlllIllIlIIlIlIlIIllIIIllIIlIllIIIlIllIlIllI}
    */
   @KeepNative
   public static native boolean nativeIsTransportReady();

   /**
    * Native provider binding [17] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13d9480} (size {@code 0x3a60})
    * SHA-256: {@code f348a211e703bdca409676017a5e0cd3293926eb92d6691033d9888073e42704}
    * JNI Signature: {@code (J)V}
    * @jniSymbol {@code lIIIIIIllIIIIlIllllIllIIlIIllIIlIIllllIIlllIIIIIIlIIlllIlIllllll}
    */
   @KeepNative
   public static native void nativeSyncClockOffset(long longVal);

   /**
    * Native bridge stub bound dynamically via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} / {@code cinewire.dll} ({@code JNI_OnLoad})
    * Original JNI class: {@code zip/nebula/client/IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}
    * @jniSymbol {@code IIllIlIlIlIIllllllIIllIIIlllIlIIllIlllIlIIIIIlIIlIlIIllIIlIlIllI}
    */
   @KeepNative
   public static native String nativeResolveProtectedString(String str);

   /**
    * Native provider binding [18] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13e3e30} (size {@code 0x250a})
    * SHA-256: {@code a4af2ffa934c7da9c6692c4c90556b17b9dc7dbf1b332470002ff1c6b9df3e73}
    * JNI Signature: {@code ()V}
    * @jniSymbol {@code IIIllIlIIlllIlIlllIllIllIllIllllIIIlIlIlIIlllIIlllIlllIIIlllIII}
    */
   @KeepNative
   public static native void nativeStartMediaWatcher();

   /**
    * Native provider binding [19] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13df720} (size {@code 0x470e})
    * SHA-256: {@code b9107065660fd2feb5d1e4ebca85f9bb25726ce06b3a3fb39c5a5ea80765c35f}
    * JNI Signature: {@code (I)Z}
    * @jniSymbol {@code lIlIIlllIllIIlllIIlIlIIlllIlIIlllIllIIlIlllIIlIllIlllIIllIlIIlIl}
    */
   @KeepNative
   public static native boolean nativeCheckAccessFlag(int idx);

   /**
    * Native bridge stub bound dynamically via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} / {@code cinewire.dll} ({@code JNI_OnLoad})
    * Original JNI class: {@code zip/nebula/client/IlllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}
    * @jniSymbol {@code lIIIIlIlIlIIllllllIIllIIIlllIlIIllIlllIlIIIIIlIIlIlIIllIIlIlIllI}
    */
   @KeepNative
   public static native void nativeConfigureBridgeBounds(int idx, int index);

   /**
    * Native provider binding [20] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x14bab30} (size {@code 0x82e9})
    * SHA-256: {@code adc10932b10b9235ec25355b844a7226c680518928c4704e417c26eb20c9f270}
    * JNI Signature: {@code ()Ljava/lang/String;}
    * @jniSymbol {@code lIIllIIlIIlIIlIIllIlllIIIIIllIlllIIIllIIIlIIIllIllIIllIIIlllIIl}
    */
   @KeepNative
   public static native String nativeGetRuntimeVersion();

   @KeepNative
   public static void onNativeBackendReconnect() {
      Objects.requireNonNull(BackendConnectionManager.INSTANCE);
      BackendConnectionManager.processCompletionCallback(((Runnable) () -> (BackendConnectionManager.INSTANCE).processTargetPrimary()));
   }

   /**
    * Native provider binding [21] registered via JNI {@code RegisterNatives}.
    * DLL: {@code abcba8a75dfd2fded11a0f0234b63cc461e1d44cf042b483dfc5d4d088c61354.tmp} (Nebula Rust provider)
    * RVA: {@code 0x13fd690} (size {@code 0x1cdf5})
    * SHA-256: {@code d5140d7cca6e9f9dca55e2d6ef23d1d81371819543cd843ecdc4cedf8e30e778}
    * JNI Signature: {@code (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;JJ)Ljava/lang/invoke/CallSite;}
    * @jniSymbol {@code llllIIIIIIlllIIIllIlIIllllIllllllIlllIllIlllIIllIIIIlllllIlIllIl}
    */
   @KeepNative
   public static native CallSite bootstrapNativeCallSite(
      Lookup lookup, String str, MethodType methodType, long longVal, long longVal2
   );
}
