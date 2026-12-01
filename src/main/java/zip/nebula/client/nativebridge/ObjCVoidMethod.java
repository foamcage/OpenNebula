package zip.nebula.client.nativebridge;

import com.sun.jna.Callback;

@KeepNative
public interface ObjCVoidMethod extends Callback {
   @KeepNative
   void invoke(long longVal, long longVal2);
}
