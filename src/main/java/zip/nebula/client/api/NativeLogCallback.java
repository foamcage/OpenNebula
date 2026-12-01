package zip.nebula.client.api;

import zip.nebula.client.nativebridge.KeepNative;

public interface NativeLogCallback {
   @KeepNative
   void log(String str, String str2);
}
